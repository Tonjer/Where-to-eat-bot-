package bot.wheretoeat.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "name_ru", nullable = false)
    private String nameRu;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "address_ru", nullable = false)
    private String addressRu;

    @Column(name = "address_en", nullable = false)
    private String addressEn;

    @Column(name = "cuisine_ru", nullable = false)
    private String cuisineRu;

    @Column(name = "cuisine_en", nullable = false)
    private String cuisineEn;
    // TODO(refactor P2): Инициализировать dishes пустым списком также при пустом конструкторе;
    // не отдавать изменяемый внутренний список. Отсутствующее поле JSON сейчас оставляет null.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "restaurant_dishes_ru",
            joinColumns = @JoinColumn(name = "restaurant_id")
    )
    @Column(name = "dish")
    private List<String> dishesRu = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "restaurant_dishes_en",
            joinColumns = @JoinColumn(name = "restaurant_id")
    )
    @Column(name = "dish")
    private List<String> dishesEn = new ArrayList<>();

    @Column(name = "average_check")
    private int averageCheck;

    public Restaurant() {
    }

    public Restaurant(
            String id,
            String name,
            String address,
            String cuisine,
            List<String> dishes,
            int averageCheck
    ) {
        this.id = id;

        this.nameRu = name;
        this.nameEn = name;

        this.addressRu = address;
        this.addressEn = address;

        this.cuisineRu = cuisine;
        this.cuisineEn = cuisine;

        this.dishesRu = dishes == null ? new ArrayList<>() : new ArrayList<>(dishes);

        this.dishesEn = dishes == null ? new ArrayList<>() : new ArrayList<>(dishes);

        this.averageCheck = averageCheck;
    }

    private boolean isEnglish(Locale locale) {
        return locale != null
                && "en".equals(locale.getLanguage());
    }

    public String getName(Locale locale) {
        return isEnglish(locale) ? nameEn : nameRu;
    }

    public String getAddress(Locale locale) {
        return isEnglish(locale) ? addressEn : addressRu;
    }

    public String getCuisine(Locale locale) {
        return isEnglish(locale) ? cuisineEn : cuisineRu;
    }

    public List<String> getDishes(Locale locale) {
        return isEnglish(locale) ? dishesEn : dishesRu;
    }

    public String getName() {
        return nameRu;
    }

    public void setName(String name) {
        this.nameRu = name;
    }

    public String getAddress() {
        return addressRu;
    }

    public void setAddress(String address) {
        this.addressRu = address;
    }

    public String getCuisine() {
        return cuisineRu;
    }

    public void setCuisine(String cuisine) {
        this.cuisineRu = cuisine;
    }

    public List<String> getDishes() {
        return dishesRu;
    }

    public void setDishes(List<String> dishes) {
        this.dishesRu = dishes == null ? new ArrayList<>() : new ArrayList<>(dishes);
    }

    public String getNameRu() {
        return nameRu;
    }

    public void setNameRu(String nameRu) {
        this.nameRu = nameRu;
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        this.nameEn = nameEn;
    }

    public String getAddressRu() {
        return addressRu;
    }

    public void setAddressRu(String addressRu) {
        this.addressRu = addressRu;
    }

    public String getAddressEn() {
        return addressEn;
    }

    public void setAddressEn(String addressEn) {
        this.addressEn = addressEn;
    }

    public String getCuisineRu() {
        return cuisineRu;
    }

    public void setCuisineRu(String cuisineRu) {
        this.cuisineRu = cuisineRu;
    }

    public String getCuisineEn() {
        return cuisineEn;
    }

    public void setCuisineEn(String cuisineEn) {
        this.cuisineEn = cuisineEn;
    }

    public List<String> getDishesRu() {
        return dishesRu;
    }

    public void setDishesRu(List<String> dishesRu) {
        this.dishesRu = dishesRu == null ? new ArrayList<>() : new ArrayList<>(dishesRu);
    }

    public List<String> getDishesEn() {
        return dishesEn;
    }

    public void setDishesEn(List<String> dishesEn) {
        this.dishesEn = dishesEn == null ? new ArrayList<>() : new ArrayList<>(dishesEn);
    }

    public int getAverageCheck() {
        return averageCheck;
    }

    public void setAverageCheck(int averageCheck) {
        this.averageCheck = averageCheck;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}