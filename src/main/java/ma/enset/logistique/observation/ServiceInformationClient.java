package ma.enset.logistique.observation;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.etat.EtatExpedition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ServiceInformationClient implements ObservateurExpedition {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void onChangementEtat(Expedition expedition, EtatExpedition ancienEtat, EtatExpedition nouvelEtat) {
        messages.add("Votre colis " + expedition.getColis().getReference()
                + " est maintenant : " + nouvelEtat.nom());
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public String getDernierMessage() {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }
}
