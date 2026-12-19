package ma.mohammed.affectation.notify;

import ma.mohammed.affectation.domain.NotificationStatus;

public final class SendResult {
    private final NotificationStatus status;
    private final String info;

    public SendResult(NotificationStatus status, String info) {
        this.status = status;
        this.info = info == null ? null : (info.length() > 480 ? info.substring(0, 480) + "…" : info);
    }

    public NotificationStatus getStatus() { return status; }
    public String getInfo() { return info; }
}
