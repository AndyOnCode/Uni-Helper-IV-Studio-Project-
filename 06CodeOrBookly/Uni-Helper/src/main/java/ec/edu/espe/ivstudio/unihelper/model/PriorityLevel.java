/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ivstudio.unihelper.model;

/**
 *
 * @author Andy Tiban, IV Studio, @ESPE
 */
public enum PriorityLevel {
    CRITICAL("Crítica"),
    HIGH("Alta"),
    MEDIUM("Media"),
    LOW("Baja"),
    COMPLETED("Completada");

    private final String label;

    PriorityLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
