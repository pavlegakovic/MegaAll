package rs.netplanet.Models;

import org.json.JSONObject;

public class ItemModel {
    String item_code,
            Sifra,
            item_name,
            Dobavljac,
            Skladiste,
            Cijena,
            Jedinicamjere,
            AkcijskaCijena,
            DatumAkcijeOd,
            DatumAkcijeDo,
            Opis,
            ZbirnaJedinicaMjere,
            CijenaZbirneJedinice;

    public String getItem_code() {
        return item_code;
    }

    public void setItem_code(String item_code) {
        this.item_code = item_code;
    }

    public String getSifra() {
        return Sifra;
    }

    public void setSifra(String sifra) {
        Sifra = sifra;
    }

    public String getItem_name() {
        return item_name;
    }

    public void setItem_name(String item_name) {
        this.item_name = item_name;
    }

    public String getDobavljac() {
        return Dobavljac;
    }

    public void setDobavljac(String dobavljac) {
        Dobavljac = dobavljac;
    }

    public String getSkladiste() {
        return Skladiste;
    }

    public void setSkladiste(String skladiste) {
        Skladiste = skladiste;
    }

    public String getCijena() {
        return Cijena;
    }

    public void setCijena(String cijena) {
        Cijena = cijena;
    }

    public String getJedinicamjere() {
        return Jedinicamjere;
    }

    public void setJedinicamjere(String jedinicamjere) {
        Jedinicamjere = jedinicamjere;
    }

    public String getAkcijskaCijena() {
        return AkcijskaCijena;
    }

    public void setAkcijskaCijena(String akcijskaCijena) {
        AkcijskaCijena = akcijskaCijena;
    }

    public String getDatumAkcijeOd() {
        return DatumAkcijeOd;
    }

    public void setDatumAkcijeOd(String datumAkcijeOd) {
        DatumAkcijeOd = datumAkcijeOd;
    }

    public String getDatumAkcijeDo() {
        return DatumAkcijeDo;
    }

    public void setDatumAkcijeDo(String datumAkcijeDo) {
        DatumAkcijeDo = datumAkcijeDo;
    }

    public String getOpis() {
        return Opis;
    }

    public void setOpis(String opis) {
        Opis = opis;
    }

    public String getZbirnaJedinicaMjere() {
        return ZbirnaJedinicaMjere;
    }

    public void setZbirnaJedinicaMjere(String zbirnaJedinicaMjere) {
        ZbirnaJedinicaMjere = zbirnaJedinicaMjere;
    }

    public String getCijenaZbirneJedinice() {
        return CijenaZbirneJedinice;
    }

    public void setCijenaZbirneJedinice(String cijenaZbirneJedinice) {
        CijenaZbirneJedinice = cijenaZbirneJedinice;
    }

    public JSONObject parseToJSON() {
        JSONObject jsonItem = new JSONObject();

        jsonItem.put("item_code", item_code);
        jsonItem.put("Sifra", Sifra);
        jsonItem.put("item_name", item_name);
        jsonItem.put("Dobavljac", Dobavljac);
        jsonItem.put("Skladiste", Skladiste);
        jsonItem.put("Cijena", Cijena);
        jsonItem.put("Jedinicamjere", Jedinicamjere);
        jsonItem.put("AkcijskaCijena", AkcijskaCijena);
        jsonItem.put("DatumAkcijeOd", DatumAkcijeOd);
        jsonItem.put("DatumAkcijeDo", DatumAkcijeDo);
        jsonItem.put("Opis", Opis);
        jsonItem.put("ZbirnaJedinicaMjere", ZbirnaJedinicaMjere);
        jsonItem.put("CijenaZbirneJedinice", CijenaZbirneJedinice);


        return jsonItem;
    }

    @Override
    public String toString() {
        return item_code + " " +
                Sifra + " " +
                item_name + " " +
                Dobavljac + " " +
                Skladiste + " " +
                Cijena + " " +
                Jedinicamjere + " " +
                AkcijskaCijena + " " +
                DatumAkcijeOd + " " +
                DatumAkcijeDo + " " +
                Opis + " " +
                ZbirnaJedinicaMjere + " " +
                CijenaZbirneJedinice + " " ;
    }

}
