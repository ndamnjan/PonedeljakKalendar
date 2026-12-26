package rs.kalendar.ponedeljak;

import org.json.*;

final class Records {
    static String encode(Entry e) {
        try {
            return new JSONObject().put("date", e.date).put("text", e.text)
                .put("start", e.start).put("end", e.end).put("rule", e.rule)
                .put("type", e.type).put("born", e.born).put("done", e.done)
                .put("contact", e.contact).put("name", e.name)
                .put("alerts", new JSONArray(e.alerts)).put("skip", new JSONArray(e.skipped)).toString();
        } catch (JSONException ex) { throw new IllegalStateException(ex); }
    }

    static Entry read(String id, String data) {
        if (!data.startsWith("{")) {
            String[] p = data.split(":", 5);
            return new Entry(id, p[4], Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                    Integer.parseInt(p[2]), Integer.parseInt(p[3]));
        }
        try {
            JSONObject o = new JSONObject(data);
            Entry e = new Entry(id, o.getString("text"), o.getInt("date"), o.getInt("start"),
                    o.getInt("end"), o.getInt("rule"));
            e.type = o.getInt("type");
            e.born = o.getInt("born");
            e.done = o.getBoolean("done");
            e.contact = o.getString("contact");
            e.name = o.getString("name");
            JSONArray a = o.getJSONArray("alerts");
            e.alerts.clear();
            for (int i=0; i<a.length(); i++) e.alerts.add(a.getInt(i));
            JSONArray skip = o.getJSONArray("skip");
            for (int i=0; i<skip.length(); i++) e.skipped.add(skip.getInt(i));
            validate(e);
            return e;
        } catch (JSONException ex) { throw new IllegalArgumentException(ex); }
    }

    static void validate(Entry e) {
        if (!e.id.matches("[a-zA-Z0-9-]{1,80}") || e.date < 10000101 || e.date > 99991231
                || Entry.key(Entry.calendar(e.date)) != e.date || e.start < -2
                || (e.timed() ? e.end <= e.start || e.end > 1440 : e.end != -1)
                || e.rule < 0 || e.rule > 4 || e.type < 0 || e.type > 5 || e.diary() != (e.type == 5)
                || (!e.contact.isEmpty() && !e.contact.startsWith("content://com.android.contacts/contacts/"))
                || e.alerts.size() > 10 || (!e.timed() && !e.alerts.isEmpty()))
            throw new IllegalArgumentException();
        for (int n : e.alerts) if (n < 0 || n > 525600) throw new IllegalArgumentException();
    }
}
