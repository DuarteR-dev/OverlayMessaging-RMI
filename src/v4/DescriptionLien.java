package v4;

import java.io.Serializable;

public class DescriptionLien implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String adresseLogiqueVoisine;
    private String ip;
    private int port;
    private int metrique;
    private String descriptionTechnique;

    public DescriptionLien(String adresseLogiqueVoisine, String ip, int port, int metrique, String descriptionTechnique) {
        this.adresseLogiqueVoisine = adresseLogiqueVoisine;
        this.ip = ip;
        this.port = port;
        this.metrique = metrique;
        this.descriptionTechnique = descriptionTechnique;
    }

    public String getAdresseLogiqueVoisine() {
        return adresseLogiqueVoisine;
    }

    public String getIp() {
        return ip;
    }

    public int getPort() {
        return port;
    }

    public int getMetrique() {
        return metrique;
    }

    public String getDescriptionTechnique() {
        return descriptionTechnique;
    }

    @Override
    public String toString() {
        return "DescriptionLien{" +
                "adresseLogiqueVoisine='" + adresseLogiqueVoisine + '\'' +
                ", ip='" + ip + '\'' +
                ", port=" + port +
                ", metrique=" + metrique +
                ", descriptionTechnique='" + descriptionTechnique + '\'' +
                '}';
    }
}
