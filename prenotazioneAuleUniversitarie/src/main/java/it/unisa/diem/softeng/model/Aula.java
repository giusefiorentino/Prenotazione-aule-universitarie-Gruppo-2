package it.unisa.diem.softeng.model;

import java.util.Objects;

public class Aula {
    private final String id;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    public Aula(String id, String nome, String edificio, int piano, int capienza) {
        this.id = id;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEdificio() {
        return edificio;
    }

    public int getPiano() {
        return piano;
    }

    public int getCapienza() {
        return capienza;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    public void setPiano(int piano) {
        this.piano = piano;
    }

    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 83 * hash + Objects.hashCode(this.id);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Aula other = (Aula) obj;
        if (!Objects.equals(this.id, other.id)) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "Aula{" + "id=" + id + ", nome=" + nome + ", edificio=" + edificio + ", piano=" + piano + ", capienza=" + capienza + '}';
    }

}
