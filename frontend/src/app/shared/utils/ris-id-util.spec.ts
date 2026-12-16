import {
  INVALID_RIS_ID_MESSAGE,
  normalizeRisId,
  RIS_ID_PATTERN,
  risIdAwareErrorMessage,
} from './ris-id-util';

describe('ris-id-util', () => {
  describe('RIS_ID_PATTERN', () => {
    const valid = [
      'ris:UE:orgunit:3000',
      'ris:FWF:funding:123',
      'RIS:ue:ORGUNIT:3000',
      ' ris:UE:orgunit:3000 ',
    ];
    const invalid = [
      'JKU',
      'ris:JKU',
      'ris:JKU:orgunit',
      'ris:JKU:orgunit:',
      'ris::orgunit:1',
      'ris:JKU:university:1',
      'foo:JKU:orgunit:1',
      'ris:JKU:orgunit:1:extra',
    ];

    valid.forEach((value) =>
      it(`accepts "${value}"`, () =>
        expect(RIS_ID_PATTERN.test(value)).toBeTrue())
    );

    invalid.forEach((value) =>
      it(`rejects "${value}"`, () =>
        expect(RIS_ID_PATTERN.test(value)).toBeFalse())
    );
  });

  describe('normalizeRisId', () => {
    [undefined, null, '', '   '].forEach((value) =>
      it(`returns undefined for ${JSON.stringify(value)}`, () =>
        expect(normalizeRisId(value)).toBeUndefined())
    );

    it('trims the value', () =>
      expect(normalizeRisId('  ris:UE:orgunit:3000 ')).toBe(
        'ris:UE:orgunit:3000'
      ));
  });
});

describe('risIdAwareErrorMessage', () => {
  it('returns the RIS ID message for INVALID_RIS_ID', () =>
    expect(risIdAwareErrorMessage({ code: 'INVALID_RIS_ID' }, 'fallback')).toBe(
      INVALID_RIS_ID_MESSAGE
    ));

  [undefined, null, 'text', { code: 'OTHER' }].forEach((error) =>
    it(`returns the fallback for ${JSON.stringify(error)}`, () =>
      expect(risIdAwareErrorMessage(error, 'fallback')).toBe('fallback'))
  );
});
