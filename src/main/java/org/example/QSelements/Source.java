package org.example.QSelements;

import java.sql.Timestamp;
import java.time.Instant;

public class Source {
    private int id;

    public Source(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getPriority() {
        return id;
    }

    public Request generateRequest(double currentTime) {
        return new Request(this, currentTime);
    }
}
