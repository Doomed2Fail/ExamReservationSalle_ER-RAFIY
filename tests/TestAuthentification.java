public class TestAuthentification {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        try (ReservationClient client = new ReservationClient("localhost", port)) {
            Response resultat = client.envoyer(new Request("AUTH", "compte-inexistant@example.invalid", "incorrect"));
            if (resultat.succes) throw new Exception("Authentification incorrecte acceptée");
            Response refus = client.envoyer(new Request("SALLES"));
            if (refus.succes) throw new Exception("Accès accordé sans authentification");
            System.out.println("Authentification incorrecte et accès non autorisé refusés : OK");
        }
    }
}
