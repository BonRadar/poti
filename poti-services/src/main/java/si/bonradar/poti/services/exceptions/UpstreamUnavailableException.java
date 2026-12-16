package si.bonradar.poti.services.exceptions;

/** Zunanji ponudnik podatkov o prevozu (LPP) ne deluje ali vrne napako. */
public class UpstreamUnavailableException extends RuntimeException {

    public UpstreamUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
