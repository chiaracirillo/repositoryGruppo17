/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule.model;

import java.util.Objects;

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
     * @pre Codice, nome ed edificio non sono null né vuoti; la capienza è maggiore di zero.
     * @post Gli attributi dell'aula contengono i valori ricevuti.
     * @throws NullPointerException Se codice, nome o edificio sono null.
     * @throws IllegalArgumentException Se codice, nome o edificio sono vuoti o la capienza è minore o uguale a zero.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = validaTesto(codice, "Il codice dell'aula");
        this.nome = validaTesto(nome, "Il nome dell'aula");
        this.edificio = validaTesto(edificio, "L'edificio dell'aula");
        this.piano = piano;
        this.capienza = validaCapienza(capienza);
    }

    private static String validaTesto(String valore, String nomeCampo) {
        Objects.requireNonNull(valore, nomeCampo + " non può essere null.");
        if (valore.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " non può essere vuoto.");
        }
        return valore;
    }

    private static int validaCapienza(int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di zero.");
        }
        return capienza;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Modifica il nome dell'aula.
     * @param nome Nuovo nome dell'aula.
     * @pre Il nome fornito non è null né vuoto.
     * @post Il nome dell'aula corrisponde al valore fornito.
     * @throws NullPointerException Se nome è null.
     * @throws IllegalArgumentException Se nome è vuoto.
     */
    public void setNome(String nome) {
        this.nome = validaTesto(nome, "Il nome dell'aula");
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return L'edificio dell'aula.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     * @return Il piano dell'aula.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Il numero massimo di posti disponibili.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Modifica l'edificio in cui si trova l'aula.
     * @param edificio Nuovo edificio dell'aula.
     * @pre L'edificio fornito non è null né vuoto.
     * @post L'edificio dell'aula corrisponde al valore fornito.
     * @throws NullPointerException Se edificio è null.
     * @throws IllegalArgumentException Se edificio è vuoto.
     */
    public void setEdificio(String edificio) {
        this.edificio = validaTesto(edificio, "L'edificio dell'aula");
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
     * @pre La capienza è maggiore di zero.
     * @post La capienza dell'aula corrisponde al valore fornito.
     * @throws IllegalArgumentException Se la capienza è minore o uguale a zero.
     */
    public void setCapienza(int capienza) {
        this.capienza = validaCapienza(capienza);
    }

}