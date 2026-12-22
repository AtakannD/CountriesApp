// Run with: node --test tools/countries-data/build-countries-json.test.mjs
import { test } from "node:test";
import assert from "node:assert/strict";
import { buildDocument, toHostedCountry, SCHEMA_VERSION } from "./build-countries-json.mjs";

const canada = {
  names: {
    common: "Canada",
    official: "Canada",
    alternates: ["CA"],
    native: { fra: { common: "Canada", official: "Canada" } },
    translations: { tur: { common: "Kanada", official: "Kanada" }, deu: { common: "Kanada", official: "Kanada" } },
  },
  codes: { alpha_2: "CA", alpha_3: "CAN" },
  capitals: [{ name: "Ottawa" }],
  flag: { description: "Red maple leaf", url_png: "https://flags.example/ca.png", url_svg: "https://flags.example/ca.svg" },
  region: "Americas",
  subregion: "North America",
  area: { kilometers: 9984670 },
  borders: ["USA"],
  calling_codes: ["1"],
  cars: { driving_side: "right", signs: ["CDN"] },
  classification: { sovereign: true, un_member: true },
  continents: ["North America"],
  demonyms: { eng: { f: "Canadian", m: "Canadian" } },
  landlocked: false,
  links: { google_maps: "https://goo.gl/maps/x" },
  population: 41859936,
  timezones: ["UTC-08:00"],
  tlds: [".ca"],
};

test("maps a v5 object onto the hosted schema", () => {
  const country = toHostedCountry(canada);
  assert.deepEqual(country.name, { common: "Canada", official: "Canada" });
  assert.deepEqual(country.altNames, ["CA", "Kanada"]);
  assert.deepEqual(country.capitals, ["Ottawa"]);
  assert.deepEqual(country.callingCodes, ["+1"]);
  assert.equal(country.areaKm2, 9984670);
  assert.equal(country.population, 41859936);
  assert.equal(country.independent, true);
  assert.deepEqual(country.car, { side: "right", signs: ["CDN"] });
  assert.equal(country.flag.png, "https://flags.example/ca.png");
});

test("skips objects without a common name and missing area becomes null", () => {
  assert.equal(toHostedCountry({ names: { official: "Nameless" } }), null);
  assert.equal(toHostedCountry({ names: { common: "X" } }).areaKm2, null);
});

test("document is sorted, de-duplicated and versioned", () => {
  const doc = buildDocument([canada, { names: { common: "Albania" } }, canada], new Date(0));
  assert.equal(doc.schemaVersion, SCHEMA_VERSION);
  assert.equal(doc.count, 2);
  assert.deepEqual(doc.countries.map((c) => c.name.common), ["Albania", "Canada"]);
  assert.equal(doc.generatedAt, "1970-01-01T00:00:00.000Z");
});
