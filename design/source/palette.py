"""Single source of truth for Pearl (concept A) colours. gen_tokens.py turns it into tokens.json / Kotlin / figcraft theme."""
PRIM = {
    "teal":   {"10": "#062A2F", "20": "#0D3F46", "30": "#155A62", "40": "#1E6B73", "70": "#4FAEB6", "80": "#6CC6CD", "90": "#BDE6E9", "95": "#DAEEF0"},
    "pearl":  {"100": "#FFFFFF", "98": "#F9F7F3", "96": "#F3F0EA", "94": "#EEEAE3", "92": "#E8E3DA", "90": "#E2DDD3", "60": "#7E8A8C"},
    "ink":    {"10": "#14313A", "30": "#3B5259", "40": "#4E6268"},
    "deep":   {"4": "#061115", "8": "#0B1A20", "12": "#0F2128", "15": "#12262D", "18": "#173038", "22": "#1D3C46", "28": "#25414A", "45": "#5F7C83", "70": "#93ABB0", "95": "#E9F1EF"},
    "lilac":  {"35": "#4B3FB0", "80": "#C3BAFF", "90": "#E9E4F7", "20": "#2B2850", "wash": "#E4DDF3", "washDark": "#1C2748"},
    "coral":  {"35": "#A7342A", "40": "#B73A27", "80": "#FF8F78", "85": "#FF9A8C", "90": "#F8E3DE", "20": "#401F1C"},
    "green":  {"35": "#1F6B47", "80": "#7FDDB0", "90": "#DDF0E6", "20": "#143B2C"},
    "amber":  {"35": "#7D5300", "80": "#F2C46B", "90": "#FBEFD6", "20": "#3A2C0E"},
    "blue":   {"35": "#2E5FA8", "80": "#9DC0F5", "90": "#E0EAF8", "20": "#1A2B45"},
    "stone":  {"40": "#5B686D", "75": "#A7B6BA", "91": "#E9E6E0", "22": "#22343A"},
}
def P(ref):  # "teal.40" -> hex
    g, s = ref.split("."); return PRIM[g][s]

# Material 3 ColorScheme roles, as references to primitives
M3 = {
 "light": {
  "primary": "teal.40", "onPrimary": "pearl.100", "primaryContainer": "teal.95", "onPrimaryContainer": "teal.20", "inversePrimary": "teal.80",
  "secondary": "ink.40", "onSecondary": "pearl.100", "secondaryContainer": "pearl.92", "onSecondaryContainer": "ink.10",
  "tertiary": "lilac.35", "onTertiary": "pearl.100", "tertiaryContainer": "lilac.90", "onTertiaryContainer": "lilac.35",
  "background": "pearl.96", "onBackground": "ink.10", "surface": "pearl.96", "onSurface": "ink.10",
  "surfaceVariant": "pearl.92", "onSurfaceVariant": "ink.40", "surfaceTint": "teal.40",
  "inverseSurface": "deep.15", "inverseOnSurface": "deep.95",
  "error": "coral.40", "onError": "pearl.100", "errorContainer": "coral.90", "onErrorContainer": "coral.35",
  "outline": "pearl.60", "outlineVariant": "pearl.90", "scrim": "deep.4",
  "surfaceBright": "pearl.98", "surfaceDim": "pearl.92",
  "surfaceContainerLowest": "pearl.100", "surfaceContainerLow": "pearl.100", "surfaceContainer": "pearl.98",
  "surfaceContainerHigh": "pearl.94", "surfaceContainerHighest": "pearl.92",
 },
 "dark": {
  "primary": "teal.80", "onPrimary": "teal.10", "primaryContainer": "deep.22", "onPrimaryContainer": "teal.90", "inversePrimary": "teal.40",
  "secondary": "deep.70", "onSecondary": "deep.8", "secondaryContainer": "deep.22", "onSecondaryContainer": "deep.95",
  "tertiary": "lilac.80", "onTertiary": "lilac.20", "tertiaryContainer": "lilac.20", "onTertiaryContainer": "lilac.80",
  "background": "deep.8", "onBackground": "deep.95", "surface": "deep.8", "onSurface": "deep.95",
  "surfaceVariant": "deep.18", "onSurfaceVariant": "deep.70", "surfaceTint": "teal.80",
  "inverseSurface": "deep.95", "inverseOnSurface": "deep.15",
  "error": "coral.80", "onError": "coral.20", "errorContainer": "coral.20", "onErrorContainer": "coral.85",
  "outline": "deep.45", "outlineVariant": "deep.28", "scrim": "deep.4",
  "surfaceBright": "deep.22", "surfaceDim": "deep.8",
  "surfaceContainerLowest": "deep.4", "surfaceContainerLow": "deep.12", "surfaceContainer": "deep.15",
  "surfaceContainerHigh": "deep.18", "surfaceContainerHighest": "deep.22",
 },
}
# Extended (brand) colours: fg / container pairs
EXT = {
 "light": {
  "statusNew": ("lilac.35", "lilac.90"), "statusInProgress": ("blue.35", "blue.90"), "statusDone": ("green.35", "green.90"),
  "statusRejected": ("coral.35", "coral.90"), "statusCancelled": ("stone.40", "stone.91"),
  "urgent": ("coral.35", "coral.90"), "priorityHigh": ("coral.35", "coral.90"), "priorityStandard": ("stone.40", "stone.91"),
  "typeCreate": ("teal.40", "teal.95"), "typeChange": ("amber.35", "amber.90"), "typeCancel": ("coral.35", "coral.90"),
  "apiOnline": ("green.35", "green.90"), "apiDegraded": ("amber.35", "amber.90"), "apiOffline": ("coral.35", "coral.90"), "apiChecking": ("ink.40", "pearl.92"),
  "tag": ("green.35", "green.90"),
 },
 "dark": {
  "statusNew": ("lilac.80", "lilac.20"), "statusInProgress": ("blue.80", "blue.20"), "statusDone": ("green.80", "green.20"),
  "statusRejected": ("coral.85", "coral.20"), "statusCancelled": ("stone.75", "stone.22"),
  "urgent": ("coral.85", "coral.20"), "priorityHigh": ("coral.85", "coral.20"), "priorityStandard": ("stone.75", "stone.22"),
  "typeCreate": ("teal.80", "deep.22"), "typeChange": ("amber.80", "amber.20"), "typeCancel": ("coral.85", "coral.20"),
  "apiOnline": ("green.80", "green.20"), "apiDegraded": ("amber.80", "amber.20"), "apiOffline": ("coral.85", "coral.20"), "apiChecking": ("deep.70", "deep.18"),
  "tag": ("green.80", "green.20"),
 },
}
# extra singles
EXT1 = {
 "light": {"card": "pearl.100", "segmentTrack": "pearl.92", "segmentSelected": "pearl.100", "navBar": "pearl.100", "navIndicator": "teal.95",
           "haloStart": "lilac.wash", "haloEnd": "pearl.96", "skeleton": "pearl.92", "skeletonHighlight": "pearl.98", "divider": "pearl.90", "accentNumber": "lilac.35", "primaryPressed": "teal.20"},
 "dark":  {"card": "deep.15", "segmentTrack": "deep.12", "segmentSelected": "deep.22", "navBar": "deep.15", "navIndicator": "deep.22",
           "haloStart": "lilac.washDark", "haloEnd": "deep.8", "skeleton": "deep.18", "skeletonHighlight": "deep.22", "divider": "deep.28", "accentNumber": "lilac.80", "primaryPressed": "teal.70"},
}
