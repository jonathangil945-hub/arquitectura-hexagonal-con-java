package co.edu.usta.schoolsports.adapter.in.web.form;

import co.edu.usta.schoolsports.core.model.Equipment;
import co.edu.usta.schoolsports.core.model.EquipmentCategory;

/** Data of the equipment HTML form. */
public class EquipmentForm {

    private String code;
    private String name;
    private EquipmentCategory category;
    private Integer totalQuantity;

    public static EquipmentForm from(Equipment e) {
        EquipmentForm f = new EquipmentForm();
        f.code = e.getCode();
        f.name = e.getName();
        f.category = e.getCategory();
        f.totalQuantity = e.getTotalQuantity();
        return f;
    }

    public int totalOrZero() {
        return totalQuantity == null ? 0 : totalQuantity;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public EquipmentCategory getCategory() { return category; }
    public void setCategory(EquipmentCategory category) { this.category = category; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(Integer totalQuantity) { this.totalQuantity = totalQuantity; }
}
