/**
 * RIS Synergy ID format: ris:[memberId]:[idType]:[id], e.g. ris:UE:orgunit:3000.
 * Mirrors RisId.parseString in the backend (idType is "funding" or "orgunit", case-insensitive).
 */
export const RIS_ID_PATTERN = /^\s*ris:[^:\s]+:(funding|orgunit):[^:\s]+\s*$/i;

export const RIS_ID_HINT =
  'Format: ris:[memberId]:[idType]:[id], e.g. ris:UE:orgunit:3000';

/** Trims the value and returns undefined for empty input, so no RIS ID is sent instead of an invalid one. */
export function normalizeRisId(value?: string | null): string | undefined {
  const trimmed = value?.trim();
  return trimmed ? trimmed : undefined;
}

export const INVALID_RIS_ID_MESSAGE = `Invalid RIS ID. ${RIS_ID_HINT}`;

/** Returns a specific message if the backend rejected the RIS ID (error code INVALID_RIS_ID), otherwise the fallback. */
export function risIdAwareErrorMessage(
  error: unknown,
  fallback: string
): string {
  const code = (error as { code?: unknown } | null | undefined)?.code;
  return code === 'INVALID_RIS_ID' ? INVALID_RIS_ID_MESSAGE : fallback;
}
