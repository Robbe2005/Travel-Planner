package be.uantwerpen.sd.project;

public class Traveller implements Observer {
    private String name;
    private int age;
    private int id;
    private String contactInfo;
    private String nationality;

    public Traveller(String name, int age, String contactInfo, String nationality, int id) {
        this.name = name;
        this.age = age;
        this.contactInfo = contactInfo;
        this.nationality = nationality;
        this.id = id;
    }

    @Override
    public void update(String event, Object payload) {
        if ("priceChanged".equals(event) && payload instanceof PriceChangeEvent change) {
            System.out.println("Notificatie voor " + name + ": prijs van '"
                    + change.item().getTitle() + "' gewijzigd van "
                    + (change.oldPrice() / 100.0) + " EUR naar "
                    + (change.newPrice() / 100.0) + " EUR.");
        }
    }

    public String getName() {
        return name;
    }

    public void changeName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void changeAge(int age) {
        this.age = age;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void changeContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getNationality() {
        return nationality;
    }

    public void changeNationality(String nationality) {
        this.nationality = nationality;
    }

    public int getId() {
        return id;
    }

    //public void changeId(int id) {
    //    this.id = id;
    //}
}
