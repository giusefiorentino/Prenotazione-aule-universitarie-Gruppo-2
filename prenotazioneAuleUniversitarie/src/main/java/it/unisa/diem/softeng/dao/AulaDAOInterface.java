/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.dao;

import it.unisa.diem.softeng.model.Aula;
import java.util.List;

/**
 *
 * @author raffa
 */
public interface AulaDAOInterface {
    void salvaTutti(List<Aula> aule);
    List<Aula> caricaTutti();
}
