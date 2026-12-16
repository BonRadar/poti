package si.bonradar.poti.api.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/** Telo napake po RFC 9457. Prazna polja se ne izpišejo. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Problem(String type, String title, int status, String detail, String instance,
                      List<ValidationError> errors) {

    /** Ena kršitev validacije: parameter ali polje in opis napake. */
    public record ValidationError(String pointer, String detail) {
    }
}
