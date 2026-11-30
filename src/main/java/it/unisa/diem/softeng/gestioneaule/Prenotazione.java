/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneaule;

/**
 *
 * @author chiar
 */
import java.time.LocalDate;
import java.time.LocalDateTime;
public class Prenotazione {
    private Aula aula;
    private Docente docenteResponsabile;
    private String tipoAttivita;
    private String denominazioneAttivita;
    private LocalDateTime inizio;
    private LocalDateTime fine;
    private boolean ricorrenzaSettimanale;
    private LocalDate termineRicorrenza;
}
