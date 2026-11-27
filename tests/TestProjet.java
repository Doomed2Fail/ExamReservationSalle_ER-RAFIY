import java.sql.*;
import java.util.concurrent.*;

public class TestProjet {
    public static void main(String[] args) throws Exception {
        int salle;
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO Salle(nom,type,capacite,disponible) VALUES('TEST_TEMPORAIRE_JAVA','Test',10,1)", Statement.RETURN_GENERATED_KEYS)) {
            p.executeUpdate(); try(ResultSet rs=p.getGeneratedKeys()) { rs.next(); salle=rs.getInt(1); }
        }
        try {
            ReservationClient[] clients=new ReservationClient[3];
            String[] emails={"taha@example.com", "amine@example.com", "sara@example.com"};
            for(int i=0;i<3;i++) {
                clients[i]=new ReservationClient("localhost", args.length > 0 ? Integer.parseInt(args[0]) : 5000);
                Response r=clients[i].envoyer(new Request("AUTH",emails[i],"1234"));
                if(!r.succes) throw new Exception("Authentification échouée : "+r.message);
            }
            ExecutorService executor=Executors.newFixedThreadPool(3);
            CountDownLatch depart=new CountDownLatch(1);
            Future<Response>[] resultats=new Future[3];
            for(int i=0;i<3;i++) {
                final int index=i;
                resultats[i]=executor.submit(() -> { depart.await(); return clients[index].envoyer(new Request("AJOUT",String.valueOf(salle),"2099-12-30","10:00:00","11:00:00","test temporaire")); });
            }
            depart.countDown();
            int succes=0;
            for(Future<Response> f:resultats) { Response r=f.get(); System.out.println(r.message); if(r.succes) succes++; }
            executor.shutdown();
            if(succes!=1) throw new Exception("Concurrence : "+succes+" succès au lieu de 1");
            Response liste=clients[0].envoyer(new Request("RESERVATIONS"));
            String id=null;
            for(String[] ligne:liste.lignes) if(ligne[2].equals(String.valueOf(salle))) id=ligne[0];
            if(id==null) throw new Exception("Réservation non trouvée");
            Response modif=clients[0].envoyer(new Request("MODIFIER",id,String.valueOf(salle),"2099-12-30","12:00:00","13:00:00","modifié"));
            if(!modif.succes) throw new Exception("Modification : "+modif.message);
            final String reservationId=id;
            ExecutorService concurrence=Executors.newFixedThreadPool(2);
            CountDownLatch debutConcurrence=new CountDownLatch(1);
            Future<Response> ajout=concurrence.submit(() -> {
                debutConcurrence.await();
                return clients[1].envoyer(new Request("AJOUT",String.valueOf(salle),"2099-12-30","14:00:00","15:00:00","test ajout concurrent"));
            });
            Future<Response> modification=concurrence.submit(() -> {
                debutConcurrence.await();
                return clients[0].envoyer(new Request("MODIFIER",reservationId,String.valueOf(salle),"2099-12-30","14:00:00","15:00:00","test modification concurrente"));
            });
            debutConcurrence.countDown();
            Response resultatAjout=ajout.get(30,TimeUnit.SECONDS);
            Response resultatModification=modification.get(30,TimeUnit.SECONDS);
            concurrence.shutdown();
            if (resultatAjout.succes == resultatModification.succes) throw new Exception("Ajout/modification concurrents : un seul doit réussir : " + resultatAjout.message + " / " + resultatModification.message);
            Response apresConcurrence=clients[0].envoyer(new Request("RESERVATIONS"));
            String idAAnnuler=null;
            int conflits=0;
            for(String[] ligne:apresConcurrence.lignes) {
                if(ligne[2].equals(String.valueOf(salle)) && ligne[3].equals("2099-12-30") && ligne[4].equals("14:00:00") && ligne[5].equals("15:00:00") && !ligne[7].equals("ANNULEE")) {
                    conflits++;
                    idAAnnuler=ligne[0];
                }
            }
            if(conflits!=1) throw new Exception("Nombre de réservations actives sur le créneau : " + conflits);
            Response annulation=clients[0].envoyer(new Request("ANNULER",idAAnnuler));
            if(!annulation.succes) throw new Exception("Annulation : " + annulation.message);
            Response apresAnnulation=clients[0].envoyer(new Request("RESERVATIONS"));
            boolean annulee=false;
            for(String[] ligne:apresAnnulation.lignes) if(ligne[0].equals(idAAnnuler) && ligne[7].equals("ANNULEE")) annulee=true;
            if(!annulee) throw new Exception("Statut d'annulation non enregistré");
            Response apresLiberation=clients[1].envoyer(new Request("AJOUT",String.valueOf(salle),"2099-12-30","14:00:00","15:00:00","test après annulation"));
            if(!apresLiberation.succes) throw new Exception("Créneau non libéré après annulation : " + apresLiberation.message);
            System.out.println("Ajout contre modification et annulation : OK");
            Response suppression=clients[0].envoyer(new Request("SUPPRIMER",id));
            if(!suppression.succes) throw new Exception("Suppression : "+suppression.message);
            for(ReservationClient c:clients) c.close();
            System.out.println("Authentification de trois utilisateurs, trois clients, conflit, lecture, modification et suppression : OK");
        } finally {
            try(Connection c=DatabaseConnection.getConnection()) {
                try(PreparedStatement p=c.prepareStatement("DELETE FROM Reservation WHERE idSalle=?")) { p.setInt(1,salle); p.executeUpdate(); }
                try(PreparedStatement p=c.prepareStatement("DELETE FROM Salle WHERE id=?")) { p.setInt(1,salle); p.executeUpdate(); }
            }
        }
    }
}
