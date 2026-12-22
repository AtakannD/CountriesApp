# countries.json

The app downloads all country data as one file from GitHub Pages:

    https://atakannd.github.io/CountriesApp/countries.json

[`publish-countries-data.yml`](../../.github/workflows/publish-countries-data.yml) rebuilds it
every Monday, on demand, and whenever this folder changes. The REST Countries API key lives only
in the `RESTCOUNTRIES_API_KEY` repository secret; the app never sees it.

On the device, Room is the single source of truth: the app replaces its country table with this
file (keeping the user's saved countries) and every screen, search included, reads from Room.

## Schema (version 1)

```jsonc
{
  "schemaVersion": 1,            // bump on breaking changes; the app rejects versions it doesn't know
  "generatedAt": "2026-12-21T00:00:00.000Z",
  "source": "REST Countries v5 (https://restcountries.com)",
  "count": 250,
  "countries": [{
    "name": { "common": "Canada", "official": "Canada" },  // common is the unique key
    "altNames": ["Kanada", "..."],  // alternates, native names, translations; used by search
    "cca2": "CA", "cca3": "CAN",
    "capitals": ["Ottawa"],
    "region": "Americas", "subregion": "North America",
    "continents": ["North America"],
    "population": 41859936,
    "areaKm2": 9984670,             // null when unknown
    "borders": ["USA"],
    "landlocked": false, "independent": true, "unMember": true,
    "demonym": { "f": "Canadian", "m": "Canadian" },        // English, nullable
    "flag": { "png": "...", "svg": "...", "alt": "..." },
    "callingCodes": ["+1"],
    "car": { "side": "right", "signs": ["CDN"] },           // nullable
    "googleMaps": "https://goo.gl/maps/...",
    "timezones": ["UTC-08:00"],
    "tlds": [".ca"]
  }]
}
```

Adding fields is not a breaking change: older app versions ignore them.

## Local run

```sh
node --test tools/countries-data/build-countries-json.test.mjs
RESTCOUNTRIES_API_KEY=your_key node tools/countries-data/build-countries-json.mjs --out site/countries.json
```

With the public `rc_live_demo` key the API returns a single sample country, so add `--min-count 0`.
