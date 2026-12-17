package prezenty;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;

public class Main {

    public static void main(String[] args) {
        KieServices ks = KieServices.Factory.get();
        KieContainer kContainer = ks.getKieClasspathContainer();

        Okno okno = new Okno();

        boolean jeszczeRaz = true;
        while (jeszczeRaz) {
            okno.nowaSesja();

            KieSession kSession = kContainer.newKieSession("ksession-prezenty");
            kSession.setGlobal("gui", okno);
            kSession.fireAllRules();
            kSession.dispose();

            jeszczeRaz = okno.koniec();
        }
        System.exit(0);
    }
}
