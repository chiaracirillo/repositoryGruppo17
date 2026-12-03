/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @brief Rappresenta una prenotazione di un'aula da parte di un docente.
 *
 * @author chiar
 */
public class Prenotazione {
    private final Aula aula;
    private final Docente docenteResponsabile;
    private final TipoAttivita tipoAttivita;
    private final String denominazioneAttivita;
    private final LocalDateTime inizio;
    private final LocalDateTime fine;
    private final boolean ricorrenzaSettimanale;
    private final LocalDate termineRicorrenza;
    private final String idSerie; // null per una prenotazione singola
    
    /**
     * @brief Crea una prenotazione con i dati specificati.
     * 
     * @param aula Aula da prenotare.
     * @param docenteResponsabile Docente responsabile dell'attività.
     * @param tipoAttivita Tipo di attività prevista.
     * @param denominazioneAttivita Nome dell'attività.
     * @param inizio Data e ora di inizio.
     * @param fine Data e ora di fine.
     * @param ricorrenzaSettimanale Indica se l'attività si ripete ogni settimana.
     * @param termineRicorrenza Data di termine della ricorrenza.
     * @param idSerie Identificativo condiviso da tutte le occorrenze della stessa serie ricorrente; null per una prenotazione singola.
     * @pre Aula e docente responsabile devono essere specificati.
     * @pre Il tipo e la denominazione dell'attività devono essere presenti.
     * @pre Inizio e fine devono essere specificati.
     * @pre La data e l'ora di inizio devono precedere quelle di fine.
     * @pre Se ricorrenzaSettimanale è true, idSerie non è null né vuoto.
     * @pre Se ricorrenzaSettimanale è false, idSerie è null.
     * @post Gli attributi della prenotazione contengono i valori ricevuti.
     * @post L'identificativo della serie è memorizzato nella prenotazione.
     */
    public Prenotazione(Aula aula, Docente docenteResponsabile, TipoAttivita tipoAttivita, String denominazioneAttivita, LocalDateTime inizio, LocalDateTime fine, boolean ricorrenzaSettimanale, LocalDate termineRicorrenza, String idSerie){
        this.aula=aula;
        this.docenteResponsabile=docenteResponsabile;
        this.tipoAttivita=tipoAttivita;
        this.denominazioneAttivita=denominazioneAttivita;
        this.inizio=inizio;
        this.fine=fine;
        this.ricorrenzaSettimanale=ricorrenzaSettimanale;
        this.termineRicorrenza=termineRicorrenza;
        this.idSerie = idSerie;
    }
    
    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     * @return L'aula prenotata.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public Aula getAula(){
        return aula;
    }
    
    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     * @return Il docente responsabile.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public Docente getDocenteResponsabile(){
        return docenteResponsabile;
    }
    
    /**
     * @brief Restituisce il tipo di attività della prenotazione
     * @return Il tipo di attività.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public TipoAttivita getTipoAttivita(){
        return tipoAttivita;
    }
    
    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return La denominazione dell'attività.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public String getDenominazioneAttivita(){
        return denominazioneAttivita;
    }
    
    /**
     * @brief Restituisce la data e l'ora di inizio.
     * @return La data e l'ora di inizio della prenotazione.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public LocalDateTime getInizio() {
        return inizio;
    }

    /**
     * @brief Restituisce la data e l'ora di fine.
     * @return La data e l'ora di fine della prenotazione.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public LocalDateTime getFine() {
        return fine;
    }

    /**
     * @brief Indica se la prenotazione ha ricorrenza settimanale.
     * @return true se ricorrente, false altrimenti.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public boolean isRicorrenzaSettimanale() {
        return ricorrenzaSettimanale;
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza.
     * @return La data di termine della ricorrenza.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public LocalDate getTermineRicorrenza() {
        return termineRicorrenza;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return L'identificativo condiviso dalla serie, oppure null se la prenotazione è singola.
     * @post Lo stato della prenotazione rimane invariato.
     */
    public String getIdSerie() {
        return idSerie;
    }
    
}