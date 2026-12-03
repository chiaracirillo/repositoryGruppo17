/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;

/**
 * @brief Rappresenta un docente responsabile di attività prenotabili.
 *
 * @author chiar
 */
public class Docente {
    private String email;
    private String nome;
    private String cognome;
    
    /**
     * @brief Crea un docente con i dati specificati.
     * 
     * @param email Email istituzionale del docente.
     * @param nome Nome del docente.
     * @param cognome Cognome del docente.
     * 
     * @pre Email, nome e cognome devono essere presenti.
     * @post Gli attributi del docente contengono i valori ricevuti.
     */
    public Docente(String email, String nome, String cognome){
        this.email=email;
        this.nome=nome;
        this.cognome=cognome;
    }
    /**
     * @brief Restituisce l'email istituzionale del docente.
     * @return L'email istituzionale del docente.
     * @post Lo stato del docente rimane invariato.
     */
    public String getEmail(){
        return email;
    }
    
    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     * @post Lo stato del docente rimane invariato.
     */
    public String getCognome(){
        return cognome;
    }
    
    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     * @post Lo stato del docente rimane invariato.
     */
    public String getNome(){
        return nome;
    }
    
    /**
     * @brief Modifica il nome del docente.
     * @param nome Nuovo nome del docente.
     * @pre Il nome fornito non deve essere nullo o vuoto.
     * @post Il nome del docente corrisponde al valore fornito.
     */
    public void setNome(String nome){
        this.nome=nome;
    }

    /**
     * @brief Modifica il cognome del docente.
     * @param cognome Nuovo cognome del docente.
     * @pre Il cognome fornito non deve essere nullo o vuoto.
     * @post Il cognome del docente corrisponde al valore fornito.
     */
    public void setCognome(String cognome){
        this.cognome=cognome;
    }

    /**
     * @brief Modifica l'email del docente.
     * @param email Nuova email del docente.
     * @pre L'email fornita non deve essere nulla o vuota.
     * @post L'email del docente corrisponde al valore fornito.
     */
    public void setEmail(String email){
        this.email=email;
    }
}