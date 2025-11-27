
package test;

import control.Controller;
import entity.*;
import database.*;
import javax.swing.*;
import java.time.LocalDate;
import java.util.ArrayList;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.sql.Timestamp;

/**
 * Classe di test per verificare il pattern BCED con MySQL
 */
public class JUnitTest{
   
    
    
public static void main(String[] args) {
        System.out.println("=== TEST PATTERN BCED CON MYSQL ===\n");
        
        try {
            // Test 1: Connessione Database
            testConnessioneDatabase();
            
            // Test 2: Registrazione Autore
            testRegistrazioneAutore();
            
            // Test 3: Login Autore
            testLoginAutore();
            
            // Test 4: Pubblicazione Poesia
            testPubblicazionePoesia();
            
            testPubblicazionePoesiaRaccoltaEsistente(); 
            
            // Test 5: Gestione Raccolte
            testGestioneRaccolte();
            
            // Test 6: Interazioni Social
            testInterazioniSocial();
            
            // Test 7: Amministratore
            testAmministratore();
            
            System.out.println("\n=== TUTTI I TEST COMPLETATI CON SUCCESSO ===");
            
        } catch (Exception e) {
            System.err.println("ERRORE durante i test: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Test 1: Connessione al Database
     */
    private static void testConnessioneDatabase() {
        System.out.println("1. TEST CONNESSIONE DATABASE");
        
        try {
            // Test connessione semplice
            String testQuery = "SELECT 1 as test";
            var resultSet = DBConnectionManager.selectQuery(testQuery);
            
            if (resultSet.next()) {
                System.out.println("✅ Connessione MySQL funzionante");
            } else {
                throw new Exception("Connessione fallita");
            }
            
            // Test lettura utenti
            UtenteDAO utenteDAO = new UtenteDAO();
            String countQuery = "SELECT COUNT(*) as total FROM Utenti";
            var countResult = DBConnectionManager.selectQuery(countQuery);
            
            if (countResult.next()) {
                int totalUsers = countResult.getInt("total");
                System.out.println(" Lettura database: " + totalUsers + " utenti trovati");
            }
            
        } catch (Exception e) {
            System.err.println(" Errore connessione database: " + e.getMessage());
            throw new RuntimeException("Test connessione fallito");
        }
    }
    
    /**
     * Test 2: Registrazione nuovo autore
     */
    private static void testRegistrazioneAutore() {
        System.out.println("\n2. TEST REGISTRAZIONE AUTORE");
        
        try {
            Controller controller = Controller.getInstance();
            
            // Dati di test
            String nome = "frangesca";
            String cognome = "Verdino";
            String email = "gfranscegsca2.verdi@test.com";
            String password = "Password123!";
            String confermaPassword = "Password123!";
            String bio = "Poeta emergente con passione per la scrittura";
            String immagine = "";
            
            boolean registrato = controller.registraAutore(
                nome, cognome, email, password, confermaPassword, bio, immagine
            );
            
            if (registrato) {
                System.out.println("✅ Registrazione autore completata");
            } else {
                System.out.println("⚠️  Registrazione fallita (forse email già esistente)");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Errore registrazione: " + e.getMessage());
        }
    }
    
    /**
     * Test 3: Login autore
     */
    private static void testLoginAutore() {
        System.out.println("\n3. TEST LOGIN AUTORE");
        
        try {
            Controller controller = Controller.getInstance();
            
            // Prova login con utente esistente
            boolean loginSuccess = controller.loginAutore("mario.rossi@email.com", "Password123!");
            
            if (loginSuccess) {
                AutoreEntity autore = controller.getAutoreCorrente();
                System.out.println("✅ Login riuscito: " + autore.getNome() + " " + autore.getCognome());
                System.out.println("   Email: " + autore.getEmail());
                System.out.println("   ID: " + autore.getID());
            } else {
                System.out.println("❌ Login fallito");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Errore login: " + e.getMessage());
        }
    }
    
    /**
     * Test 4: Pubblicazione poesia
     */
    /**
 * Test 4: Pubblicazione poesia
 */
private static void testPubblicazionePoesia() {
    System.out.println("\n4. TEST PUBBLICAZIONE POESIA");
    
    try {
        Controller controller = Controller.getInstance();
        
        if (!controller.isAutoreLoggato()) {
            System.out.println("⚠️  Autore non loggato - skip test pubblicazione");
            return;
        }
        
        // Dati poesia di test
        String titolo = "Test del Mattino";
        String testo = "Il sole sorge lentamente, illuminando il mondo con i suoi raggi dorati. "
                     + "Un nuovo giorno inizia, pieno di promesse e speranze. "
                     + "La natura si risveglia in un coro di colori e suoni.";
        
        ArrayList<String> tags = new ArrayList<>();
        tags.add("mattino");
        tags.add("natura");
        tags.add("speranza");
        
        String raccolta = "Riflessioni Quotidiane";
        String descrizioneRaccolta = "Pensieri e riflessioni sul quotidiano";
        boolean pubblica = true;
        boolean creaRaccoltaNuova = true;  // <-- PARAMETRO AGGIUNTO
        
        long idPoesia = controller.pubblicaPoesia(
            titolo, 
            testo, 
            tags, 
            pubblica, 
            raccolta, 
            descrizioneRaccolta,
            creaRaccoltaNuova  // <-- PASSA IL PARAMETRO
        );
        
        if (idPoesia != -1) {
            System.out.println("✅ Poesia pubblicata con ID: " + idPoesia);
            System.out.println("   Titolo: " + titolo);
            System.out.println("   Raccolta: " + raccolta);
        } else {
            System.out.println("❌ Pubblicazione poesia fallita");
        }
        
    } catch (Exception e) {
        System.err.println("❌ Errore pubblicazione: " + e.getMessage());
        e.printStackTrace();
    }
}
    
/**
 * Test 4b: Pubblicazione poesia in raccolta esistente
 */
private static void testPubblicazionePoesiaRaccoltaEsistente() {
    System.out.println("\n4b. TEST PUBBLICAZIONE IN RACCOLTA ESISTENTE");
    
    try {
        Controller controller = Controller.getInstance();
        
        if (!controller.isAutoreLoggato()) {
            System.out.println("⚠️  Autore non loggato - skip test");
            return;
        }
        
        // Verifica se esistono raccolte
        ArrayList<String> raccolte = controller.getTitoliRaccolte();
        if (raccolte.isEmpty()) {
            System.out.println("⚠️  Nessuna raccolta esistente - skip test");
            return;
        }
        
        // Usa la prima raccolta disponibile
        String raccoltaEsistente = raccolte.get(0);
        System.out.println("📚 Uso raccolta esistente: " + raccoltaEsistente);
        
        String titolo = "Secondo Test";
        String testo = "Una seconda poesia nella stessa raccolta. "
                     + "Verifica che il sistema gestisca correttamente "
                     + "l'inserimento in raccolte già create.";
        
        ArrayList<String> tags = new ArrayList<>();
        tags.add("test");
        tags.add("verifica");
        
        long idPoesia = controller.pubblicaPoesia(
            titolo, 
            testo, 
            tags, 
            true,  // pubblica
            raccoltaEsistente,  // usa raccolta esistente
            null,  // descrizione non necessaria
            false  // NON creare nuova raccolta
        );
        
        if (idPoesia != -1) {
            System.out.println("✅ Poesia pubblicata con ID: " + idPoesia);
            System.out.println("   Aggiunta alla raccolta: " + raccoltaEsistente);
        } else {
            System.out.println("❌ Pubblicazione fallita");
        }
        
    } catch (Exception e) {
        System.err.println("❌ Errore: " + e.getMessage());
        e.printStackTrace();
    }
}

    /**
     * Test 5: Gestione raccolte
     */
    private static void testGestioneRaccolte() {
        System.out.println("\n5. TEST GESTIONE RACCOLTE");
        
        try {
            Controller controller = Controller.getInstance();
            
            if (!controller.isAutoreLoggato()) {
                System.out.println("⚠️  Autore non loggato - skip test raccolte");
                return;
            }
            
            AutoreEntity autore = controller.getAutoreCorrente();
            ArrayList<RaccoltaEntity> raccolte = autore.getRaccolteAutore();
            
            System.out.println("✅ Raccolte trovate: " + raccolte.size());
            for (RaccoltaEntity raccolta : raccolte) {
                System.out.println("   - " + raccolta.getTitolo() + " (" + raccolta.getPoesie().size() + " poesie)");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Errore gestione raccolte: " + e.getMessage());
        }
    }
    
    /**
     * Test 6: Interazioni social
     */
    private static void testInterazioniSocial() {
        System.out.println("\n6. TEST INTERAZIONI SOCIAL");
        
        try {
            Controller controller = Controller.getInstance();
            
            if (!controller.isAutoreLoggato()) {
                System.out.println("⚠️  Autore non loggato - skip test interazioni");
                return;
            }
            
            // Test visualizzazione feed
            ArrayList<PoesiaEntity> feed = controller.visualizzaFeed();
            System.out.println("✅ Feed caricato: " + feed.size() + " poesie");
            
            // Test metti cuore (se ci sono poesie nel feed)
            if (!feed.isEmpty()) {
                PoesiaEntity primaPoesia = feed.get(0);
                boolean cuoreAggiunto = controller.mettiCuore(primaPoesia.getIdPoesia());
                
                if (cuoreAggiunto) {
                    System.out.println("✅ Cuore aggiunto alla poesia: " + primaPoesia.getTitolo());
                }
                
                // Test commento
                boolean commentoAggiunto = controller.commentaPoesia(
                    primaPoesia.getIdPoesia(), 
                    "Bellissima poesia! Complimenti all'autore."
                );
                
                if (commentoAggiunto) {
                    System.out.println("✅ Commento aggiunto alla poesia");
                }
            }
            
        } catch (Exception e) {
            System.err.println("❌ Errore interazioni social: " + e.getMessage());
        }
    }
    
    /**
 * Test 7: Funzionalità amministratore
 */
private static void testAmministratore() {
    System.out.println("\n7. TEST FUNZIONALITÀ AMMINISTRATORE");

    try {
        Controller controller = Controller.getInstance();

        // Logout utente corrente (autore o admin)
        if (controller.isAutoreLoggato() || controller.isAmministratoreLoggato()) {
            controller.logout(); // ✅ effettivo logout
            System.out.println("⚠️  Logout utente corrente per test admin");
        }

        // Login come amministratore
        boolean adminLogin = controller.loginAmministratore("admin@poesieonline.it", "Admin123!");

        if (adminLogin) {
            System.out.println("✅ Login amministratore riuscito");

            // Test report
            LocalDate inizio = LocalDate.of(2024, 1, 1);
            LocalDate fine = LocalDate.now();

            // ✅ Conversione in Timestamp per compatibilità DB
            Timestamp inizioTS = Timestamp.valueOf(inizio.atStartOfDay());
            Timestamp fineTS = Timestamp.valueOf(fine.atStartOfDay());

            System.out.println("📊 Generazione report poesie...");
            controller.generaReportPoesieIntervallo(inizioTS, fineTS);

            System.out.println("📊 Generazione report autori attivi...");
            controller.generaReportAutoriAttivi();

            System.out.println("📊 Generazione report tag più usati...");
            controller.generaReportTagPiuUsati();

        } else {
            System.out.println("⚠️  Login amministratore fallito (credenziali di test non corrette)");
        }

    } catch (Exception e) {
        System.err.println("❌ Errore test amministratore: " + e.getMessage());
        e.printStackTrace(); // ✅ utile per debug
    }
}

    /**
     * Test avanzato: Verifica consistenza dati
     */
    private static void testConsistenzaDati() {
        System.out.println("\n8. TEST CONSISTENZA DATI");
        
        try {
            // Test Entity -> DAO -> Database
            AutoreEntity autore = new AutoreEntity("mario.rossi@email.com");
            
            System.out.println("✅ Entity caricata: " + autore.getNome() + " " + autore.getCognome());
            System.out.println("   Poesie: " + autore.getPoesiePubblicate().size());
            System.out.println("   Raccolte: " + autore.getRaccolteAutore().size());
            
            // Test statistiche
            String stats = autore.visualizzaStatistiche();
            System.out.println("📈 Statistiche: " + stats);
            
        } catch (Exception e) {
            System.err.println("❌ Errore consistenza dati: " + e.getMessage());
        }
    }
}
