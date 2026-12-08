package domain.validator;

import domain.CererePrietenie;

/** Validates the participants, status and date of a friend request. */
public class CererePrietenieValidator implements Validator<CererePrietenie> {
    /** Creates the friend request validation strategy. */
    public CererePrietenieValidator() {}

    /**
     * Checks the rules for the supplied friend request.
     * @param entity the request to validate
     * @throws ValidationException if a participant, the status or the date is missing, or the user invites himself
     */
    @Override
    public void validate(CererePrietenie entity) {
        if (entity == null) throw new ValidationException("Cererea nu poate fi null!");
        if (entity.getFrom() == null || entity.getTo() == null) {
            throw new ValidationException("Expeditorul si destinatarul sunt obligatorii!");
        }
        if (entity.getFrom().equals(entity.getTo())) {
            throw new ValidationException("Nu iti poti trimite o cerere de prietenie tie insuti!");
        }
        if (entity.getStatus() == null) throw new ValidationException("Statusul cererii este obligatoriu!");
        if (entity.getDate() == null) throw new ValidationException("Data cererii este obligatorie!");
    }
}
