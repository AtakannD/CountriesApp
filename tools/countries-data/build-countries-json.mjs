#!/usr/bin/env node
// Builds the single countries.json the app downloads from GitHub Pages.
//
// Source: REST Countries v5 (https://restcountries.com/docs/countries), paged.
// The output schema is ours (see README.md next to this file), so the app never
// depends on the upstream API shape or ships an API key.
//
// Usage:
//   RESTCOUNTRIES_API_KEY=... node build-countries-json.mjs --out site/countries.json
//   node build-countries-json.mjs --out out.json --min-count 0   # demo key smoke test
//
// No dependencies: needs Node 18+ (global fetch).

import { mkdir, writeFile } from "node:fs/promises";
import { dirname } from "node:path";

export const SCHEMA_VERSION = 1;

// No trailing slash: the API answers 404 with one (the demo key hides this, it accepts any path).
const API_BASE = "https://api.restcountries.com/countries/v5";
const PAGE_LIMIT = 100;
const MAX_PAGES = 10;
const OMITTED_FIELDS = "leaders";

function parseArgs(argv) {
  const args = { out: "site/countries.json", minCount: 200 };
  for (let i = 0; i < argv.length; i++) {
    if (argv[i] === "--out") args.out = argv[++i];
    else if (argv[i] === "--min-count") args.minCount = Number(argv[++i]);
    else throw new Error(`Unknown argument: ${argv[i]}`);
  }
  return args;
}

async function fetchPage(apiKey, offset) {
  const url = new URL(API_BASE);
  url.searchParams.set("limit", String(PAGE_LIMIT));
  url.searchParams.set("offset", String(offset));
  url.searchParams.set("response_fields_omit", OMITTED_FIELDS);
  const response = await fetch(url, { headers: { Authorization: `Bearer ${apiKey}` } });
  if (!response.ok) {
    const detail = (await response.text()).slice(0, 300);
    throw new Error(`GET ${url} -> ${response.status} ${response.statusText} ${detail}`);
  }
  return response.json();
}

export async function fetchAllCountries(apiKey) {
  const objects = [];
  let offset = 0;
  for (let page = 0; page < MAX_PAGES; page++) {
    const body = await fetchPage(apiKey, offset);
    const pageObjects = body?.data?.objects ?? [];
    objects.push(...pageObjects);
    offset += pageObjects.length;
    const meta = body?.data?.meta ?? {};
    const more = meta.more ?? (meta.total != null ? offset < meta.total : pageObjects.length >= PAGE_LIMIT);
    if (pageObjects.length === 0 || !more) return objects;
  }
  throw new Error(`Gave up after ${MAX_PAGES} pages; the API kept reporting more results.`);
}

const nonBlank = (value) => (typeof value === "string" && value.trim() !== "" ? value.trim() : null);
const strings = (list) => (Array.isArray(list) ? list.map(nonBlank).filter(Boolean) : []);

/** Other names a user may type: alternates, native names and translations. */
function alternateNames(names, common, official) {
  const out = new Set();
  const add = (value) => {
    const name = nonBlank(value);
    if (name && name !== common && name !== official) out.add(name);
  };
  strings(names?.alternates).forEach(add);
  for (const group of [names?.native, names?.translations]) {
    for (const entry of Object.values(group ?? {})) {
      add(entry?.common);
      add(entry?.official);
    }
  }
  return [...out].sort((a, b) => a.localeCompare(b));
}

/** Maps one v5 object onto the hosted schema. Returns null without a common name. */
export function toHostedCountry(dto) {
  const common = nonBlank(dto?.names?.common);
  if (!common) return null;
  const official = nonBlank(dto.names.official) ?? common;
  const callingCodes = strings(dto.calling_codes).map((code) => (code.startsWith("+") ? code : `+${code}`));
  const demonym = dto.demonyms?.eng;
  const area = dto.area?.kilometers;

  return {
    name: { common, official },
    altNames: alternateNames(dto.names, common, official),
    cca2: nonBlank(dto.codes?.alpha_2),
    cca3: nonBlank(dto.codes?.alpha_3),
    capitals: (dto.capitals ?? []).map((capital) => nonBlank(capital?.name)).filter(Boolean),
    region: nonBlank(dto.region),
    subregion: nonBlank(dto.subregion),
    continents: strings(dto.continents),
    population: Number.isFinite(dto.population) ? dto.population : 0,
    areaKm2: Number.isFinite(area) ? area : null,
    borders: strings(dto.borders),
    landlocked: dto.landlocked === true,
    independent: dto.classification?.sovereign === true,
    unMember: dto.classification?.un_member === true,
    demonym: demonym ? { f: nonBlank(demonym.f), m: nonBlank(demonym.m) } : null,
    flag: {
      png: nonBlank(dto.flag?.url_png),
      svg: nonBlank(dto.flag?.url_svg),
      alt: nonBlank(dto.flag?.description),
    },
    callingCodes,
    car: dto.cars ? { side: nonBlank(dto.cars.driving_side), signs: strings(dto.cars.signs) } : null,
    googleMaps: nonBlank(dto.links?.google_maps),
    timezones: strings(dto.timezones),
    tlds: strings(dto.tlds),
  };
}

export function buildDocument(objects, generatedAt = new Date()) {
  const byName = new Map();
  for (const country of objects.map(toHostedCountry).filter(Boolean)) {
    if (!byName.has(country.name.common)) byName.set(country.name.common, country);
  }
  const countries = [...byName.values()].sort((a, b) => a.name.common.localeCompare(b.name.common));
  return {
    schemaVersion: SCHEMA_VERSION,
    generatedAt: generatedAt.toISOString(),
    source: "REST Countries v5 (https://restcountries.com)",
    count: countries.length,
    countries,
  };
}

async function main() {
  const args = parseArgs(process.argv.slice(2));
  const apiKey = process.env.RESTCOUNTRIES_API_KEY;
  if (!apiKey) throw new Error("Set RESTCOUNTRIES_API_KEY (use rc_live_demo for a one-country smoke test).");

  const document = buildDocument(await fetchAllCountries(apiKey));
  if (document.count < args.minCount) {
    throw new Error(`Only ${document.count} countries (expected at least ${args.minCount}); not writing ${args.out}.`);
  }

  await mkdir(dirname(args.out), { recursive: true });
  await writeFile(args.out, JSON.stringify(document) + "\n");
  console.log(`Wrote ${document.count} countries to ${args.out}`);
}

// Run only as a script, not when imported by the tests.
if (process.argv[1]?.endsWith("build-countries-json.mjs")) {
  main().catch((error) => {
    console.error(error.message);
    process.exit(1);
  });
}
