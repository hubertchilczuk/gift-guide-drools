package prezenty;

import java.util.List;

public interface Komunikacja {

    String pytanieJednokrotne(String tresc, List<String> odpowiedzi);

    List<String> pytanieWielokrotne(String tresc, List<String> odpowiedzi);

    int pytanieLiczbowe(String tresc);

    void pokazPrezent(String nazwa, String uzasadnienie);
}
