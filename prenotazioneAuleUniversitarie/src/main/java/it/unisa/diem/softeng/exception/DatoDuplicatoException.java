/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.exception;

/**
 *
 * @author giuse
 */
public class DatoDuplicatoException extends Exception {

    /**
     * Creates a new instance of <code>DatoDuplicatoException</code> without
     * detail message.
     */
    public DatoDuplicatoException() {
    }

    /**
     * Constructs an instance of <code>DatoDuplicatoException</code> with the
     * specified detail message.
     *
     * @param msg the detail message.
     */
    public DatoDuplicatoException(String msg) {
        super(msg);
    }
}
