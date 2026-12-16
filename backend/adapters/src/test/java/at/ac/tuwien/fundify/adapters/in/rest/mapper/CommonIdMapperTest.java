package at.ac.tuwien.fundify.adapters.in.rest.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import at.ac.tuwien.fundify.domain.common.ERisIdType;
import at.ac.tuwien.fundify.domain.common.RisId;
import at.ac.tuwien.fundify.domain.common.exceptions.InvalidRisIdException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class CommonIdMapperTest {

  private final CommonIdMapper mapper = CommonIdMapper.INSTANCE;

  @Test
  void givenValidRisId_whenStringToRisId_thenReturnsRisId() {
    RisId result = mapper.stringToRisId("ris:UE:orgunit:3000");

    assertEquals(new RisId("UE", ERisIdType.ORGUNIT, "3000"), result);
  }

  @Test
  void givenValidRisIdWithSurroundingWhitespace_whenStringToRisId_thenReturnsTrimmedRisId() {
    RisId result = mapper.stringToRisId("  ris:UE:orgunit:3000 ");

    assertEquals(new RisId("UE", ERisIdType.ORGUNIT, "3000"), result);
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"", "   "})
  void givenNullOrBlank_whenStringToRisId_thenReturnsNull(String source) {
    assertNull(mapper.stringToRisId(source));
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "JKU",
      "ris:JKU",
      "ris:JKU:orgunit",
      "ris:JKU:orgunit:",
      "ris::orgunit:1",
      "ris:JKU:university:1",
      "foo:JKU:orgunit:1",
      "ris:JKU:orgunit:1:extra"
  })
  void givenInvalidRisId_whenStringToRisId_thenThrowsInvalidRisIdException(String source) {
    assertThrows(InvalidRisIdException.class, () -> mapper.stringToRisId(source));
  }
}
