package si.bonradar.poti.api.error;

import jakarta.ws.rs.core.Response;
import java.util.List;

/** Sestavi odgovor application/problem+json; uporabljajo ga vsi mapperji. */
final class Problems {

    static final String MEDIA_TYPE = "application/problem+json";
    private static final String TYPE_BASE = "https://api.bonradar.si/problems/";

    private Problems() {
    }

    static Response response(Response.StatusType status, String type, String detail, String instance) {
        return response(status, type, detail, instance, null);
    }

    static Response response(Response.StatusType status, String type, String detail, String instance,
                             List<Problem.ValidationError> errors) {
        var problem = new Problem(TYPE_BASE + type, status.getReasonPhrase(), status.getStatusCode(),
                detail, instance, errors);
        return Response.status(status).type(MEDIA_TYPE).entity(problem).build();
    }
}
