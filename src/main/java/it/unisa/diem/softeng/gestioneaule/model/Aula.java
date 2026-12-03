/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;

/**
 * @brief Rappresenta un'aula prenotabile del sistema.
 *
 * @author chiar
 */
public class Aula {

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Crea un oggetto Aula con i dati specificati.
     *
     * @param codice Codice identificativo dell'aula.
     * @param nome Nome dell'aula.
     * @param edificio Edificio in cui si trova l'aula.
     * @param piano Piano dell'edificio.
     * @param capienza Numero massimo di posti disponibili.
     *
     * @pre Codice, nome ed edificio devono essere presenti
     *      e la capienza deve essere maggiore di zero.
     * @post Gli attributi dell'aula contengono i valori ricevuti.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice dell'aula.
     * @post Lo stato dell'aula rimane invariato.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Modifica il nome dell'aula.
     * @param nome Nuovo nome dell'aula.
     * @pre Il nome fornito non deve essere nullo o vuoto.
     * @post Il nome dell'aula corrisponde al valore fornito.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     * @post Lo stato dell'aula rimane invariato.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return L'edificio dell'aula.
     * @post lo stato dell'aula rimane invariato.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     * @return Il piano dell'aula.
     * @post Lo stato dell'aula rimane invariato.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Il numero massimo di posti disponibili.
     * @post Lo stato dell'aula rimane invariato.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Modifica l'edificio in cui si trova l'aula.
     * @param edificio Nuovo edificio dell'aula.
     * @pre L'edificio fornito non deve essere nullo o vuoto.
     * @post L'edificio dell'aula corrisponde al valore fornito.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Modifica il piano in cui si trova l'aula.
     * @param piano Nuovo piano dell'aula.
     * @post Il piano dell'aula corrisponde al valore fornito.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Modifica la capienza massima dell'aula.
     * @param capienza Nuova capienza dell'aula.
     * @pre La capienza deve essere maggiore di zero.
     * @post La capienza dell'aula corrisponde al valore fornito.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

}