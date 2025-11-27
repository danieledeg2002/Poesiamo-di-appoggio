
package database;

import java.util.ArrayList;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.sql.Connection;
import java.sql.PreparedStatement;

import java.time.LocalDateTime;


public class PoesiaDAO{
    private long IDPoesiaD;
    private String titolo;
    private String testo;
    private ArrayList<String> tag;
    private boolean pubblica;
    private LocalDateTime dataPubblicazione;
    private AutoreDAO autore;
    private RaccoltaDAO raccolta;
    private int cuore;
    private ArrayList<CommentoDAO> commento;
    
    //costruttore di default
    public PoesiaDAO(){
        this.tag=new ArrayList<String>();
        this.pubblica=false;
        this.autore=new AutoreDAO();
        this.raccolta=new RaccoltaDAO();
        this.commento=new ArrayList<CommentoDAO>();
        
    }
    
    //costruttore per inizializzare tramite oggetto DAO gia definito
    public PoesiaDAO(PoesiaDAO poesia){
        this.IDPoesiaD=poesia.getIDPoesiaD();
        this.titolo=poesia.getTitolo();
        this.testo=poesia.getTesto();
        this.tag=poesia.getTag();
        this.pubblica=poesia.getPubblica();
        this.dataPubblicazione=poesia.getDataPubblicazione();
        this.autore=poesia.getAutore();
        this.raccolta=poesia.getRaccolta();
        this.cuore=poesia.getCuore();
        this.commento=poesia.getCommenti();
    }
    
     //costruttore per inizializzare tramite chiave primaria
    public PoesiaDAO(long ID){
        super();
        this.IDPoesiaD=ID;
        readPoesia();
        readAutore();
        readRaccolta();
        
        
        
    }
    
    
    
    //metodi get
    public long getIDPoesiaD(){
        return this.IDPoesiaD;
    }
    
    public String getTitolo(){
        return this.titolo;
    }
    
    public String getTesto(){
        return this.testo;
    }
    
    public ArrayList<String> getTag(){
        return this.tag;
    }
    
    public boolean getPubblica(){
        return this.pubblica;
    }
    
    public LocalDateTime getDataPubblicazione(){
        return this.dataPubblicazione;
    }
    
    public AutoreDAO getAutore(){
        return this.autore;
    }
    
    public RaccoltaDAO getRaccolta(){
        return this.raccolta;
    }
    
    public int getCuore(){
        return this.cuore;
    }
    
    public ArrayList<CommentoDAO> getCommenti(){
        return this.commento;
    }
    
    //metodi set
    public void setIDPoesiaD(long ID){
        this.IDPoesiaD=ID;
    }
    
    public void setTitolo(String titolo){
        this.titolo=titolo;
    }
    
    public void setTesto(String testo){
        this.testo=testo;
    }
    
    public void setTag(ArrayList<String> tag){
        this.tag=tag;
    }
    
    public void setPubblica(boolean pubblica){
        this.pubblica=pubblica;
    }
    
    public void setDataPubblicazione(LocalDateTime dataPubblicazione){
        this.dataPubblicazione=dataPubblicazione;
    }
    
    public void setAutore(AutoreDAO autore){
        this.autore=autore;
    }
    
    public void setRaccolta(RaccoltaDAO RDAO){
        this.raccolta=RDAO;
    }
    
    public void setCuore(int cuore){
        this.cuore=cuore;
    }
    
    public void setCommento(ArrayList<CommentoDAO> commento){
        this.commento=commento;
    }
    
   
    
    //creazione nuov ID per nuovo utente
    //trova il max ID e fa +1
    public long getNuovoID(){
        int maxID=0;
        String query="SELECT MAX(ID) FROM Poesie";
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            if(rs.next()){
                maxID=rs.getInt("MAX(ID)");
            }
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
        return maxID+1;
    }
    
    //creazione nuova poesia nel DB
    //creazione nuova poesia nel DB
    /*
public boolean createPoesia(long ID, String titolo, String testo, ArrayList<String> tag, boolean pubblica, LocalDateTime dataPubblicazione){
    int rows = 0;
    
    // ✅ QUERY CORRETTA con prepared statement
    String query = "INSERT INTO Poesie (Titolo, Testo, Pubblica, DataPubblicazione, IDUtente, IDRaccolta, NumCuori) VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    try {
        String tagsString = String.join(",", tag);
        Long idAutore = (this.autore != null) ? this.autore.getIDUtenteD() : null;
        Long idRaccolta = (this.raccolta != null) ? this.raccolta.getIDRaccoltaD() : null;
        
        // ✅ CONVERTI LocalDateTime in Timestamp per MySQL
        java.sql.Timestamp timestamp = java.sql.Timestamp.valueOf(dataPubblicazione);
        
        rows = DBConnectionManager.updateQueryWithParams(
            query,
            titolo,                    // Titolo
            testo,                     // Testo  
            pubblica,                  // Pubblica
            timestamp,                 // DataPubblicazione (come Timestamp)
            idAutore,                  // IDUtente
            idRaccolta,                // IDRaccolta (può essere null)
            0                          // NumCuori iniziali
        );
        
    } catch (ClassNotFoundException | SQLException e) {
        System.err.println("Errore durante la pubblicazione: " + e.getMessage());
        e.printStackTrace();
    }
    
    return rows > 0;
}*/
    
    //creazione nuova poesia nel DB
public boolean createPoesia(long ID, String titolo, String testo, ArrayList<String> tag, boolean pubblica, LocalDateTime dataPubblicazione){
    int rows = 0;
    
    // ✅ QUERY CORRETTA con prepared statement
    String query = "INSERT INTO Poesie (Titolo, Testo, Pubblica, DataPubblicazione, IDUtente, IDRaccolta, NumCuori) VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    try {
        System.out.println("DEBUG createPoesia: Data ricevuta = " + dataPubblicazione);
        
        Connection conn = DBConnectionManager.getConnection();
        PreparedStatement stmt = conn.prepareStatement(query);
        
        Long idAutore = (this.autore != null) ? this.autore.getIDUtenteD() : null;
        Long idRaccolta = (this.raccolta != null) ? this.raccolta.getIDRaccoltaD() : null;
        
        // Imposta i parametri
        stmt.setString(1, titolo);
        stmt.setString(2, testo);
        stmt.setBoolean(3, pubblica);
        stmt.setTimestamp(4, java.sql.Timestamp.valueOf(dataPubblicazione)); // ✅ CONVERSIONE CORRETTA
        stmt.setLong(5, idAutore);
        
        if (idRaccolta != null) {
            stmt.setLong(6, idRaccolta);
        } else {
            stmt.setNull(6, java.sql.Types.BIGINT);
        }
        
        stmt.setInt(7, 0); // NumCuori iniziali
        
        System.out.println("DEBUG createPoesia: Eseguendo query con timestamp: " + java.sql.Timestamp.valueOf(dataPubblicazione));
        
        rows = stmt.executeUpdate();
        stmt.close();
        
        System.out.println("DEBUG createPoesia: Righe inserite = " + rows);
        
    } catch (ClassNotFoundException | SQLException e) {
        System.err.println("DEBUG createPoesia: Errore durante la pubblicazione: " + e.getMessage());
        e.printStackTrace();
    }
    
    return rows > 0;
}
    
    
    //lettura poesie nel DB tramite ID, 101
    public void readPoesia(){
        String query ="SELECT *FROM Poesie WHERE ID= "+this.IDPoesiaD;
        
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            if(rs.next()){
                //per convertire local date in string
                String dataPubblicazioneString=new String();
                dataPubblicazioneString=rs.getString("dataPubblicazione");
                LocalDateTime dataPubblicazione=LocalDateTime.parse(dataPubblicazioneString);
                
                this.setDataPubblicazione(dataPubblicazione);
                this.setTitolo(titolo);
                this.setTesto(testo);
                this.setTag(tag);
                this.setPubblica(pubblica);
                this.setAutore(autore);
                this.setRaccolta(raccolta);
                this.setCuore(cuore);
                this.setCommento(commento);
            }
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
    }
    
    //lettura autore di una poesia da DB, 137
    public void readAutore(){
        this.autore=new AutoreDAO();
        String query="SELECT Au.ID, Au.nome, Au.cognome"+" FROM Autori Au JOIN Poesie Po ON Au.ID=Po.IDPoesia"+"WHERE Po.ID= "+this.IDPoesiaD;
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            if(rs.next()){
                this.getAutore().setIDUtenteD(rs.getLong("ID"));
                this.getAutore().setEmail(rs.getString("Email"));
                this.getAutore().setPassword(rs.getString("Password"));
                this.getAutore().setNome(rs.getString("Nome"));
                this.getAutore().setCognome(rs.getString("Cognome"));
                
            }
            
            this.getAutore().readUtente();
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
    }
    
    //lettura raccolta nella quale e la poesia da DB
    public void readRaccolta(){
	String query="SELECT Ra.ID, Ra.titolo, Ra.descrizione"+ "FROM Raccolte Ra JOIN Poesie Po"+ "ON Ra.ID = Po.IDRaccolta"+ "WHERE Po.ID="+this.IDPoesiaD;
	try{
	    ResultSet rs=DBConnectionManager.selectQuery(query);
	    if(rs.next()){
		this.raccolta=new RaccoltaDAO();
                this.getRaccolta().setIDRaccoltaD(rs.getLong("ID Raccolta"));
                this.getRaccolta().setTitolo(rs.getString("Titolo"));
		this.getRaccolta().setDescrizione(rs.getString("Descrizione"));
	    }
            this.getRaccolta().readListaPoesie();
			
	}catch(SQLException|ClassNotFoundException e){
	        e.printStackTrace();
        }
    }
	
    //lettura commenti di una poesia nel DB
    public void readCommenti(){
        String query="SELECT Co.ID, Co.Testo, Co.DataPubblicazione, Co.AutoreCommento"+
                "FROM Commenti Co JOIN Poesie Po"+"ON Co.ID=Po.IDCommento"+"WHERE Po.ID="+this.IDPoesiaD;
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            if(rs.next()){
                this.commento=new ArrayList<CommentoDAO>();
                //this.getCommenti().s //da finire
            }
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
    }
    
    //aggiorno poesia nel DB
    public boolean updatePoesia(){
        String query="UPDATE Poesie SET titolo='"+this.titolo+ 
                      "', testo='"+this.testo + 
                      "', pubblica="+this.pubblica+ 
                      ", dataPubblicazione='"+this.dataPubblicazione+ 
                      "', IDRaccolta="+this.raccolta.getIDRaccoltaD()+ 
                      " WHERE ID="+this.IDPoesiaD;
        try{
            int rows=DBConnectionManager.updateQuery(query);
            return rows>0;
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    
    //cancellazione poesia dal DB
    public boolean deletePoesia(){
        String query="DELETE FROM Poesie WHERE ID="+this.IDPoesiaD;
        try{
            int rows=DBConnectionManager.updateQuery(query);
            return rows>0;
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    //aggiungi cuore a una poesia
    public void addCuore(long IDUtente){
        String queryInsert="INSERT INTO Cuori (IDUtente, IDPoesia) VALUES ("+IDUtente+", "+this.IDPoesiaD+")";
        String queryUpdate="UPDATE Poesie SET cuore = cuore + 1 WHERE ID="+this.IDPoesiaD;
        try{
            DBConnectionManager.updateQuery(queryInsert);
            DBConnectionManager.updateQuery(queryUpdate);
            this.cuore++;
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
    }

    //aggiungi commento a una poesia
    public boolean addCommento(CommentoDAO commento){
        String query="INSERT INTO Commenti (IDPoesia, IDAutore, Testo, DataPubblicazione) VALUES ("+
                      this.IDPoesiaD+", "+commento.getAutoreCommento().getIDUtenteD()+", '"+
                      commento.getTesto()+"', '"+commento.getDataPubblicazione()+"')";
        try{
            int rows=DBConnectionManager.updateQuery(query);
            if (rows>0){
                this.commento.add(commento);
                return true;
            }
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
        return false;
    }

    
    //per mostrare gli ultimi tre commenti di una poesia
    public ArrayList<CommentoDAO> getUltimiCommenti(){
        ArrayList<CommentoDAO> ultimiTreCommenti=new ArrayList<>();
        String query="SELECT * FROM Commenti WHERE IDPoesia="+this.IDPoesiaD+ 
                       " ORDER BY DataPubblicazione DESC LIMIT 3";
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            while(rs.next()){
                CommentoDAO CDAO=new CommentoDAO();
                CDAO.setIDCommentoD(rs.getLong("ID"));
                CDAO.setTesto(rs.getString("Testo"));
                CDAO.setDataPubblicazione(LocalDateTime.parse(rs.getString("DataPubblicazione")));
                ultimiTreCommenti.add(CDAO);
            }
        } catch (ClassNotFoundException|SQLException e) {
            e.printStackTrace();
        }
        return ultimiTreCommenti;
    }

    //per mostarre le ultime 5 poesie nel feed
  /*  public static ArrayList<PoesiaDAO> getFeedAutoriDiversi(long IDAutore){
        ArrayList<PoesiaDAO> feed=new ArrayList<>();
        String query="SELECT * FROM Poesie WHERE pubblica=true AND IDUtente <> "+IDAutore+ 
                   " ORDER BY dataPubblicazione DESC LIMIT 5";
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            while(rs.next()){
                PoesiaDAO PDAO=new PoesiaDAO();
                PDAO.setIDPoesiaD(rs.getLong("ID"));
                PDAO.setTitolo(rs.getString("Titolo"));
                PDAO.setTesto(rs.getString("Testo"));
                PDAO.setDataPubblicazione(LocalDateTime.parse(rs.getString("DataPubblicazione")));
                feed.add(PDAO);
            }
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
        return feed;
    } 
*/
    
public static ArrayList<PoesiaDAO> getFeedAutoriDiversi(long IDAutore){
    ArrayList<PoesiaDAO> feed = new ArrayList<>();
    
    // ✅ CORREGGE LA QUERY - usa "Pubblica" invece di "pubblica" e "IDUtente" invece di "IDUtente"
    String query = "SELECT * FROM Poesie WHERE Pubblica = true AND IDUtente <> " + IDAutore + 
                   " ORDER BY DataPubblicazione DESC LIMIT 5";
    
    try{
        ResultSet rs = DBConnectionManager.selectQuery(query);
        
        // ✅ FORMATTER PER LA DATA
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        while(rs.next()){
            PoesiaDAO PDAO = new PoesiaDAO();
            PDAO.setIDPoesiaD(rs.getLong("ID"));
            PDAO.setTitolo(rs.getString("Titolo"));
            PDAO.setTesto(rs.getString("Testo"));
            
            // ✅ PARSING CORRETTO DELLA DATA
            String dataStr = rs.getString("DataPubblicazione");
            LocalDateTime dataPubblicazione = LocalDateTime.parse(dataStr, formatter);
            PDAO.setDataPubblicazione(dataPubblicazione);
            
            feed.add(PDAO);
        }
    } catch(ClassNotFoundException | SQLException e){
        e.printStackTrace();
    }
    return feed;
}
    
    //per vedere statistiche
    public static void getStatisticheAutore(long IDAutore){
        try {
            String queryCuoriTotali="SELECT SUM(cuore) AS totCuori FROM Poesie WHERE IDAutore="+IDAutore;
            String queryCommentiTotali="SELECT COUNT(Co.ID) AS totCommenti FROM Commenti Co JOIN Poesie Po ON Co.IDPoesia=Po.ID WHERE Po.IDAutore="+IDAutore;
            String queryTopPoesia="SELECT Titolo FROM Poesie WHERE IDAutore="+IDAutore+" ORDER BY cuore DESC LIMIT 1";
        
            ResultSet rs1=DBConnectionManager.selectQuery(queryCuoriTotali);
            ResultSet rs2=DBConnectionManager.selectQuery(queryCommentiTotali);
            ResultSet rs3=DBConnectionManager.selectQuery(queryTopPoesia);
        
            if(rs1.next()&&rs2.next()&&rs3.next()){
                System.out.println("Totale cuori: " + rs1.getInt("totCuori"));
                System.out.println("Totale commenti: " + rs2.getInt("totCommenti"));
                System.out.println("Poesia più apprezzata: " + rs3.getString("Titolo"));
        }
    } catch (ClassNotFoundException|SQLException e) {
        e.printStackTrace();
    }
        
        //FATTO
}

    
    
    
    
    
    
    
    
    
    
    
    
}
