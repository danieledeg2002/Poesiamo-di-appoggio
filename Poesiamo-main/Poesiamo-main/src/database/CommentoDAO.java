
package database;

import java.time.LocalDateTime;
import java.sql.SQLException;
import java.sql.ResultSet;


public class CommentoDAO{
    private long IDCommentoD;
    private String testo;
    private LocalDateTime dataPubblicazione;
    private AutoreDAO autoreCommento;
    
    //costruttore di default
    public CommentoDAO(){
        super();
        this.autoreCommento=new AutoreDAO();
    }
    
    //costruttore per inizializzare tramite chiave primaria
    public CommentoDAO(long IDCommentoD){
        super();
        this.IDCommentoD=IDCommentoD;
        
    }
    
    //costruttore per inizializzare tramite oggetto DAO gia definito
    public CommentoDAO(CommentoDAO CDAO){
        this.IDCommentoD=CDAO.getIDCommentoD();
        this.testo=CDAO.getTesto();
        this.dataPubblicazione=CDAO.getDataPubblicazione();
        this.autoreCommento=CDAO.getAutoreCommento();
    }
    
    //metodi get
    public long getIDCommentoD(){
        return this.IDCommentoD;
    }
    
    public String getTesto(){
        return this.testo;
    }
    
    public LocalDateTime getDataPubblicazione(){
        return this.dataPubblicazione;
    }
    
    public AutoreDAO getAutoreCommento(){
        return this.autoreCommento;
    }
    
    //metodi set
    public void setIDCommentoD(long IDCommentoD){
        this.IDCommentoD=IDCommentoD;
    }
    
    public void setTesto(String testo){
        this.testo=testo;
    }
    
    public void setDataPubblicazione(LocalDateTime dataPubblicazione){
        this.dataPubblicazione=dataPubblicazione;
    }
    
    public void setAutoreCommento(AutoreDAO ADAO){
        this.autoreCommento=ADAO;
    }
    
    //nuovoID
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
    
    //crea commento
    public void createCommento(long IDPoesia){
        String query="INSERT INTO Commenti (Testo, DataPubblicazione, AutoreCommento, IDPoesia) VALUES ('" 
                   +this.testo+"', '"+this.dataPubblicazione.toString()+"', " 
                   +this.autoreCommento.IDUtenteD+", "+this.getNuovoID()+")";
        try{
            DBConnectionManager.updateQuery(query);
            // eventualmente aggiornare IDCommentoD con l'ID generato dal DB
        }catch(ClassNotFoundException | SQLException e){
            e.printStackTrace();
        }
    }

    
    //lettura da DB del commento tramite ID
    public void readCommento(){
        String query="SELECT * FROM Commenti WHERE ID="+this.IDCommentoD;
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            if(rs.next()){
                // testo del commento
                this.setTesto(rs.getString("Testo"));
            
                // data pubblicazione
                String dataString=rs.getString("DataPubblicazione");
                if(dataString!=null&&!dataString.isEmpty()){
                    this.setDataPubblicazione(LocalDateTime.parse(dataString));
                }
            
                // autore del commento
                long IDAutore= rs.getLong("AutoreCommento");
                AutoreDAO ADAO=new AutoreDAO();   //usa il costruttore di default
                ADAO.setIDUtenteD(IDAutore); //imposta l'ID
                ADAO.readAutore(); //legge tutti i dati dell'autore dal DB
                this.setAutoreCommento(ADAO);
            }
        }catch(ClassNotFoundException | SQLException e){
            e.printStackTrace();
        }
    }


    
    //lettura da DB del commento tramite Autore
    public void readCommentoByAutore(){
        String query ="SELECT * FROM Commenti WHERE AutoreCommento="+this.autoreCommento;
        try{
            ResultSet rs=DBConnectionManager.selectQuery(query);
            if(rs.next()){
                this.setTesto(rs.getString("Testo"));
                String dataPubblicazioneString=new String();
                dataPubblicazioneString=rs.getString("dataPubblicazione");
                LocalDateTime dataPubblicazione=LocalDateTime.parse(dataPubblicazioneString);
                //this.dataPubblicazione(rs.getArray("Data pubblicazione"));
                //this.setAutoreCommento(rs.getObject("", type));
            }
        }catch(ClassNotFoundException|SQLException e){
            e.printStackTrace();
        }
    }    
    
    
    //non so se vogliamo metterlo
    public void updateCommento(){
    String query="UPDATE Commenti SET Testo='"+this.testo+"' WHERE ID="+this.IDCommentoD;
        try{
            DBConnectionManager.updateQuery(query);
        }catch(ClassNotFoundException | SQLException e){
            e.printStackTrace();
        }
    }

    //cancella commento
    public void deleteCommento(){
        String query="DELETE FROM Commenti WHERE ID="+this.IDCommentoD;
        try{
            DBConnectionManager.updateQuery(query);
        }catch(ClassNotFoundException | SQLException e){
            e.printStackTrace();
        }
    }
    
    
//FATTO
    
}