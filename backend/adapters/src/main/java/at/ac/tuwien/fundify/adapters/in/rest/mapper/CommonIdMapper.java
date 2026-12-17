package at.ac.tuwien.fundify.adapters.in.rest.mapper;

import at.ac.tuwien.fundify.domain.annotating.UniversityId;
import at.ac.tuwien.fundify.domain.common.CallId;
import at.ac.tuwien.fundify.domain.common.FunderId;
import at.ac.tuwien.fundify.domain.common.ProgramId;
import at.ac.tuwien.fundify.domain.common.RisId;
import at.ac.tuwien.fundify.domain.common.VocabularyId;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CommonIdMapper {

    CommonIdMapper INSTANCE = Mappers.getMapper(CommonIdMapper.class);

    /**
     * Maps a RIS ID coming from a client. Blank values are treated as "no RIS ID". Invalid values throw
     * {@link at.ac.tuwien.fundify.domain.common.exceptions.InvalidRisIdException}, which is returned as 400.
     */
    default RisId stringToRisId(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        return RisId.parseString(source.trim());
    }

    default String risIdToString(RisId source) {
        return source != null ? source.toString() : null;
    }

    default String idToString(FunderId source) {
        return source != null ? source.value() : null;
    }

    default String idToString(ProgramId source) {
        return source != null ? source.value() : null;
    }

    default String idToString(CallId source) {
        return source != null ? source.value() : null;
    }

    default String idToString(UniversityId source) {
        return source != null ? source.value() : null;
    }

    default String idToString(VocabularyId source) {
        return source != null ? source.value() : null;
    }

    default FunderId stringToFunderId(String id) {
        return id != null ? new FunderId(id) : null;
    }

    default CallId stringToCallId(String id) {
        return id != null ? new CallId(id) : null;
    }

    default ProgramId stringToProgramId(String id) {
        return id != null ? new ProgramId(id) : null;
    }

    default UniversityId stringToUniversityId(String value) {
        return value != null ? new UniversityId(value) : null;
    }

    default VocabularyId stringToVocabularyId(String id) {
        return id != null ? new VocabularyId(id) : null;
    }

}
