package rs.netplanet.Models;

import org.json.JSONObject;

public class ItemModel {

    private String
            ean,
            mm,
            product_hierarhy,
            brand,
            model,
            sap_name,
            focus_tariff_name,
            focus_tariff_monthly_fee,
            standalone_price,
            price_in_focus_tariff,
            installment_HW_price_in_recommended_tariff_devided_by_24,
            sum_of_recommended_tariff_monthly_fee_and_installment,
            price_in_focus_tariff_with_10_discount,
            old_price,
            os,
            display,
            front_camera,
            back_camera,
            processor,
            memory,
            batery,
            short_characteristics_router,
            template,
            focus_tariff_name_with_uz,
            cameras,
            price_in_focus_tariff_with_din,
            focus_tariff_monthly_fee_with_din,
            bottom_text_1_din,
            sum_of_recommended_tariff_monthly_fee_and_installment_with_din,
            bottom_text_not_1_din,
            router_text_1,
            router_text_2,
            router_text_3,
            router_text_4,
            router_text_5,
            bottom_text_not_1_din_promo,
            bottom_text_1_din_promo,
            discount_monetary,
            discounted_price,
            discounted_installment,
            discounted_all_for,
            old_price_with_din,
            old_sum_of_recommended_tariff_monthly_fee_and_installment_with_din,
            link,
            acc_condition,
            upfront,
            ecorating,
            five_g;

    // ===================== Getters/Setters =====================

    public String getEan() { return ean; }
    public void setEan(String ean) { this.ean = ean; }

    public String getMm() { return mm; }
    public void setMm(String mm) { this.mm = mm; }

    public String getProduct_hierarhy() { return product_hierarhy; }
    public void setProduct_hierarhy(String product_hierarhy) { this.product_hierarhy = product_hierarhy; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getSap_name() { return sap_name; }
    public void setSap_name(String sap_name) { this.sap_name = sap_name; }

    public String getFocus_tariff_name() { return focus_tariff_name; }
    public void setFocus_tariff_name(String focus_tariff_name) { this.focus_tariff_name = focus_tariff_name; }

    public String getFocus_tariff_monthly_fee() { return focus_tariff_monthly_fee; }
    public void setFocus_tariff_monthly_fee(String focus_tariff_monthly_fee) { this.focus_tariff_monthly_fee = focus_tariff_monthly_fee; }

    public String getStandalone_price() { return standalone_price; }
    public void setStandalone_price(String standalone_price) { this.standalone_price = standalone_price; }

    public String getPrice_in_focus_tariff() { return price_in_focus_tariff; }
    public void setPrice_in_focus_tariff(String price_in_focus_tariff) { this.price_in_focus_tariff = price_in_focus_tariff; }

    public String getInstallment_HW_price_in_recommended_tariff_devided_by_24() { return installment_HW_price_in_recommended_tariff_devided_by_24; }
    public void setInstallment_HW_price_in_recommended_tariff_devided_by_24(String v) { this.installment_HW_price_in_recommended_tariff_devided_by_24 = v; }

    public String getSum_of_recommended_tariff_monthly_fee_and_installment() { return sum_of_recommended_tariff_monthly_fee_and_installment; }
    public void setSum_of_recommended_tariff_monthly_fee_and_installment(String v) { this.sum_of_recommended_tariff_monthly_fee_and_installment = v; }

    public String getPrice_in_focus_tariff_with_10_discount() { return price_in_focus_tariff_with_10_discount; }
    public void setPrice_in_focus_tariff_with_10_discount(String v) { this.price_in_focus_tariff_with_10_discount = v; }

    public String getOld_price() { return old_price; }
    public void setOld_price(String old_price) { this.old_price = old_price; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }

    public String getDisplay() { return display; }
    public void setDisplay(String display) { this.display = display; }

    public String getFront_camera() { return front_camera; }
    public void setFront_camera(String front_camera) { this.front_camera = front_camera; }

    public String getBack_camera() { return back_camera; }
    public void setBack_camera(String back_camera) { this.back_camera = back_camera; }

    public String getProcessor() { return processor; }
    public void setProcessor(String processor) { this.processor = processor; }

    public String getMemory() { return memory; }
    public void setMemory(String memory) { this.memory = memory; }

    public String getBatery() { return batery; }
    public void setBatery(String batery) { this.batery = batery; }

    public String getShort_characteristics_router() { return short_characteristics_router; }
    public void setShort_characteristics_router(String short_characteristics_router) { this.short_characteristics_router = short_characteristics_router; }

    public String getTemplate() { return template; }
    public void setTemplate(String template) { this.template = template; }

    public String getFocus_tariff_name_with_uz() { return focus_tariff_name_with_uz; }
    public void setFocus_tariff_name_with_uz(String focus_tariff_name_with_uz) { this.focus_tariff_name_with_uz = focus_tariff_name_with_uz; }

    public String getCameras() { return cameras; }
    public void setCameras(String cameras) { this.cameras = cameras; }

    public String getPrice_in_focus_tariff_with_din() { return price_in_focus_tariff_with_din; }
    public void setPrice_in_focus_tariff_with_din(String v) { this.price_in_focus_tariff_with_din = v; }

    public String getFocus_tariff_monthly_fee_with_din() { return focus_tariff_monthly_fee_with_din; }
    public void setFocus_tariff_monthly_fee_with_din(String v) { this.focus_tariff_monthly_fee_with_din = v; }

    public String getBottom_text_1_din() { return bottom_text_1_din; }
    public void setBottom_text_1_din(String bottom_text_1_din) { this.bottom_text_1_din = bottom_text_1_din; }

    public String getSum_of_recommended_tariff_monthly_fee_and_installment_with_din() { return sum_of_recommended_tariff_monthly_fee_and_installment_with_din; }
    public void setSum_of_recommended_tariff_monthly_fee_and_installment_with_din(String v) { this.sum_of_recommended_tariff_monthly_fee_and_installment_with_din = v; }

    public String getBottom_text_not_1_din() { return bottom_text_not_1_din; }
    public void setBottom_text_not_1_din(String bottom_text_not_1_din) { this.bottom_text_not_1_din = bottom_text_not_1_din; }

    public String getRouter_text_1() { return router_text_1; }
    public void setRouter_text_1(String router_text_1) { this.router_text_1 = router_text_1; }

    public String getRouter_text_2() { return router_text_2; }
    public void setRouter_text_2(String router_text_2) { this.router_text_2 = router_text_2; }

    public String getRouter_text_3() { return router_text_3; }
    public void setRouter_text_3(String router_text_3) { this.router_text_3 = router_text_3; }

    public String getRouter_text_4() { return router_text_4; }
    public void setRouter_text_4(String router_text_4) { this.router_text_4 = router_text_4; }

    public String getRouter_text_5() { return router_text_5; }
    public void setRouter_text_5(String router_text_5) { this.router_text_5 = router_text_5; }

    public String getBottom_text_not_1_din_promo() { return bottom_text_not_1_din_promo; }
    public void setBottom_text_not_1_din_promo(String v) { this.bottom_text_not_1_din_promo = v; }

    public String getBottom_text_1_din_promo() { return bottom_text_1_din_promo; }
    public void setBottom_text_1_din_promo(String v) { this.bottom_text_1_din_promo = v; }

    public String getDiscount_monetary() { return discount_monetary; }
    public void setDiscount_monetary(String discount_monetary) { this.discount_monetary = discount_monetary; }

    public String getDiscounted_price() { return discounted_price; }
    public void setDiscounted_price(String discounted_price) { this.discounted_price = discounted_price; }

    public String getDiscounted_installment() { return discounted_installment; }
    public void setDiscounted_installment(String discounted_installment) { this.discounted_installment = discounted_installment; }

    public String getDiscounted_all_for() { return discounted_all_for; }
    public void setDiscounted_all_for(String discounted_all_for) { this.discounted_all_for = discounted_all_for; }

    public String getOld_price_with_din() { return old_price_with_din; }
    public void setOld_price_with_din(String old_price_with_din) { this.old_price_with_din = old_price_with_din; }

    public String getOld_sum_of_recommended_tariff_monthly_fee_and_installment_with_din() { return old_sum_of_recommended_tariff_monthly_fee_and_installment_with_din; }
    public void setOld_sum_of_recommended_tariff_monthly_fee_and_installment_with_din(String v) { this.old_sum_of_recommended_tariff_monthly_fee_and_installment_with_din = v; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public String getAcc_condition() { return acc_condition; }
    public void setAcc_condition(String acc_condition) { this.acc_condition = acc_condition; }

    public String getUpfront() { return upfront; }
    public void setUpfront(String upfront) { this.upfront = upfront; }

    public String getEcorating() { return ecorating; }
    public void setEcorating(String ecorating) { this.ecorating = ecorating; }

    public String getFive_g() { return five_g; }
    public void setFive_g(String five_g) { this.five_g = five_g; }

    // ===================== JSON =====================

    public JSONObject parseToJSON() {
        JSONObject jsonItem = new JSONObject();

        // MAPIRANJE ZA API
        jsonItem.put("item_code", ean);        // ean -> item_code
        jsonItem.put("item_name", sap_name);   // sap_name -> item_name

        // ostala polja saljes kako jesu (po nazivima iz CSV-a)
        jsonItem.put("mm", mm);
        jsonItem.put("product_hierarhy", product_hierarhy);
        jsonItem.put("brand", brand);
        jsonItem.put("model", model);


        jsonItem.put("focus_tariff_name", focus_tariff_name);
        jsonItem.put("focus_tariff_monthly_fee", focus_tariff_monthly_fee);
        jsonItem.put("standalone_price", standalone_price);
        jsonItem.put("price_in_focus_tariff", price_in_focus_tariff);
        jsonItem.put("installment_HW_price_in_recommended_tariff_devided_by_24", installment_HW_price_in_recommended_tariff_devided_by_24);
        jsonItem.put("sum_of_recommended_tariff_monthly_fee_and_installment", sum_of_recommended_tariff_monthly_fee_and_installment);
        jsonItem.put("price_in_focus_tariff_with_10_discount", price_in_focus_tariff_with_10_discount);
        jsonItem.put("old_price", old_price);
        jsonItem.put("os", os);
        jsonItem.put("display", display);
        jsonItem.put("front_camera", front_camera);
        jsonItem.put("back_camera", back_camera);
        jsonItem.put("processor", processor);
        jsonItem.put("memory", memory);
        jsonItem.put("batery", batery);
        jsonItem.put("short_characteristics_router", short_characteristics_router);
        jsonItem.put("template", template);
        jsonItem.put("focus_tariff_name_with_uz", focus_tariff_name_with_uz);
        jsonItem.put("cameras", cameras);
        jsonItem.put("price_in_focus_tariff_with_din", price_in_focus_tariff_with_din);
        jsonItem.put("focus_tariff_monthly_fee_with_din", focus_tariff_monthly_fee_with_din);
        jsonItem.put("bottom_text_1_din", bottom_text_1_din);
        jsonItem.put("sum_of_recommended_tariff_monthly_fee_and_installment_with_din", sum_of_recommended_tariff_monthly_fee_and_installment_with_din);
        jsonItem.put("bottom_text_not_1_din", bottom_text_not_1_din);
        jsonItem.put("router_text_1", router_text_1);
        jsonItem.put("router_text_2", router_text_2);
        jsonItem.put("router_text_3", router_text_3);
        jsonItem.put("router_text_4", router_text_4);
        jsonItem.put("router_text_5", router_text_5);
        jsonItem.put("bottom_text_not_1_din_promo", bottom_text_not_1_din_promo);
        jsonItem.put("bottom_text_1_din_promo", bottom_text_1_din_promo);
        jsonItem.put("discount_monetary", discount_monetary);
        jsonItem.put("discounted_price", discounted_price);
        jsonItem.put("discounted_installment", discounted_installment);
        jsonItem.put("discounted_all_for", discounted_all_for);
        jsonItem.put("old_price_with_din", old_price_with_din);
        jsonItem.put("old_sum_of_recommended_tariff_monthly_fee_and_installment_with_din", old_sum_of_recommended_tariff_monthly_fee_and_installment_with_din);
        jsonItem.put("link", link);
        jsonItem.put("acc_condition", acc_condition);
        jsonItem.put("upfront", upfront);
        jsonItem.put("ecorating", ecorating);
        jsonItem.put("five_g", five_g);

        return jsonItem;
    }


    @Override
    public String toString() {
        return String.join(" ; ",
                n(ean),
                n(mm),
                n(product_hierarhy),
                n(brand),
                n(model),
                n(sap_name),
                n(focus_tariff_name),
                n(focus_tariff_monthly_fee),
                n(standalone_price),
                n(price_in_focus_tariff),
                n(installment_HW_price_in_recommended_tariff_devided_by_24),
                n(sum_of_recommended_tariff_monthly_fee_and_installment),
                n(price_in_focus_tariff_with_10_discount),
                n(old_price),
                n(os),
                n(display),
                n(front_camera),
                n(back_camera),
                n(processor),
                n(memory),
                n(batery),
                n(short_characteristics_router),
                n(template),
                n(focus_tariff_name_with_uz),
                n(cameras),
                n(price_in_focus_tariff_with_din),
                n(focus_tariff_monthly_fee_with_din),
                n(bottom_text_1_din),
                n(sum_of_recommended_tariff_monthly_fee_and_installment_with_din),
                n(bottom_text_not_1_din),
                n(router_text_1),
                n(router_text_2),
                n(router_text_3),
                n(router_text_4),
                n(router_text_5),
                n(bottom_text_not_1_din_promo),
                n(bottom_text_1_din_promo),
                n(discount_monetary),
                n(discounted_price),
                n(discounted_installment),
                n(discounted_all_for),
                n(old_price_with_din),
                n(old_sum_of_recommended_tariff_monthly_fee_and_installment_with_din),
                n(link),
                n(acc_condition),
                n(upfront),
                n(ecorating),
                n(five_g)
        );
    }

    private String n(String s) {
        return s == null ? "" : s;
    }
}
