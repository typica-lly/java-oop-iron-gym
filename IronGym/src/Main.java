import java.util.ArrayList;
import java.util.Scanner;

enum MembershipType{
    BASIC(100.0, 1), GOLD(250.0, 2), PREMIUM(500.0, 3);


    private double price;
    private int priority;

    MembershipType(double price , int priority){
        this.price = price;
        this.priority = priority;
    }

    public double getPrice() {return price;}
    public int getPriority() {return priority;}
}

enum TrainingType{
    YOGA("YOGA"),
    CROSSFIT("CROSSFIT"),
    POWERLIFTING("POWERLIFTING"),
    CARDIO("CARDIO");
    private String trainingType;
    TrainingType(String trainingType){
        this.trainingType = trainingType;
    }

    public String getTrainingType() {
        return trainingType;
    }
}

abstract class Person{
    protected String name;
    protected String id;
    public Person(String name, String id){
        this.name = name;
        this.id = id;
    }

    public abstract void showInfo();

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }
}

class Client extends Person{
    private MembershipType membershipType;
    private double balance;
    private ArrayList<TrainingType> completedTrainings = new ArrayList<>();
    public Client(String name ,
                  String id,
                  MembershipType membershipType,
                  double balance){
        super(name, id);
        this.membershipType = membershipType;
        this.balance = balance;
    }

    public boolean subscriptionLevel(int requiredPriority){
        return this.membershipType.getPriority() >= requiredPriority;
    }

    public void recordTraining(TrainingType type , Trainer trainer){
        completedTrainings.add(type);
        System.out.printf("Your Training Type - %s | Your trainer - %s\n",type.getTrainingType() , trainer.getName());
    }

    public void deductBalance(double amount){
        this.balance += amount;
    }

    @Override
    public void showInfo(){
        System.out.printf("Your Clients Name - %s\n " +
                        "Your Id - %s\n " +
                        "Your Membership Type - %s\n " +
                        "Your balance - %f\n",
                name ,
                id ,
                membershipType ,
                balance );
    }

    public double getBalance(){ return balance;}

    @Override
    public String getId() {
        return super.getId();
    }
}

class Trainer extends Person{
    private TrainingType specialization;
    private boolean isVip;
    private double hourlyRate;
    public Trainer(String name ,
                   String id ,
                   TrainingType specialization,
                   boolean isVip ,
                   double hourlyRate){
        super(name, id);
        this.specialization = specialization;
        this.isVip = isVip;
        this.hourlyRate = hourlyRate;
    }



    @Override
    public void showInfo(){
        String status = isVip ? "Vip Coach" : "Standard Coach";
        System.out.printf("=== Trainer Profile ===\n" +
                "Name: %s\n" +
                "Specialization: %s\n" +
                "Status: %s\n" +
                "Hourly Rate: %.2f\n",
                name ,
                specialization ,
                status,
                hourlyRate);
    }

    public boolean isVip() {return isVip;}
    public double getHourlyRate() {return hourlyRate;}
    public TrainingType getSpecialization() {return specialization;}
}


interface GymOperations{
    void registration(Client client);
    void hireCoach(Trainer trainer);
    boolean sessionBooking(String clientId , String trainerId);
}

class Gym implements GymOperations{
    private String gymName;
    private ArrayList<Client> clients;
    private ArrayList<Trainer> trainers ;

    public Gym(String gymName){
        this.gymName = gymName;
        this.clients = new ArrayList<>();
        this.trainers = new ArrayList<>();
    }

    private Trainer findTrainer(String id){
        for (Trainer t : trainers){
            if (t.getId().equals(id)) return t;
        }
        return null;
    }

    public Client findClient(String id){
        for(Client c : clients){
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    @Override public void registration(Client client){
        clients.add(client);
        System.out.printf("Client: %s | registered in : %s\n", client.getName() , gymName);
    }

    @Override public void hireCoach(Trainer trainer){
        trainers.add(trainer);
        System.out.printf("Coach: %s | hired to: %s | Trainers Id: %s | Trainers specialization: %s| Trainers Hourly Rate: %.2f\n",
                trainer.getName(),
                gymName,
                trainer.getId(),
                trainer.getSpecialization(),
                trainer.getHourlyRate());
    }

    @Override public boolean sessionBooking(String clientId, String trainerId){
        Client client = findClient(clientId);
        Trainer trainer = findTrainer(trainerId);


        if (client == null || trainer == null){
            System.out.println("Error: Client or Trainer not found");
            return false;
        }

        if(trainer.isVip() && !client.subscriptionLevel(3)){
            System.out.printf("Access Denied: Coach: %s is VIP. Please upgrape your membership to Premium\n", trainer.getName());
            return false;
        }

        double price = trainer.getHourlyRate();
        if (client.getBalance() < price){
            System.out.printf("Denied: Insufficient funds. Training cost: %.2f. Your balance: %.2f\n",price , client.getBalance());
            return false;
        }

        client.deductBalance(price);
        client.recordTraining(trainer.getSpecialization(), trainer);

        System.out.printf("Success! Training booked with: %s. Training cost: %.2f\n", trainer.getName(), price);
        return true;
    }

    public void showAllMembers(){
        System.out.printf("--- Clients of %s ---\n", gymName);
        for (Client c : clients) c.showInfo();

        System.out.printf("--- Trainers of %s ---\n", gymName);
        for (Trainer t : trainers) t.showInfo();
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner userInput = new Scanner(System.in);
        Gym myGym = new Gym("Iron Gym");

        myGym.hireCoach(new Trainer("Mike", "T1", TrainingType.POWERLIFTING , true , 300));
        myGym.hireCoach(new Trainer("Adam", "T2", TrainingType.CARDIO , false , 150));
        myGym.hireCoach(new Trainer("Alex", "T3", TrainingType.YOGA, false , 250));

        myGym.registration(new Client("Ruslan", "C1", MembershipType.BASIC , 100));
        myGym.registration(new Client("Den" , "C2", MembershipType.PREMIUM, 250));
        myGym.registration(new Client("Sasha", "C3", MembershipType.GOLD, 600));

        int choice = 0;
        while (choice != 6) {
            System.out.println("\n--- Gym Management System ---");
            System.out.println("1. Register New Client");
            System.out.println("2. Hire New Coach");
            System.out.println("3. Show All Members");
            System.out.println("4. Book Training Session");
            System.out.println("5. Top up Client Balance");
            System.out.println("6. Exit");
            System.out.print("Select an option: ");

            try {
                choice = Integer.parseInt(userInput.nextLine());
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Please enter your clients name: ");
                    String clientsName = userInput.nextLine();

                    System.out.print("Please enter you id: ");
                    String clientsId = userInput.nextLine();

                    System.out.print("Please enter your balance: ");
                    double balance = Double.parseDouble(userInput.nextLine());

                    System.out.println("Please choose your Membership Type: ");
                    System.out.println("1-BASIC | 2-GOLD | 3-PREMIUM");
                    System.out.print("Your choice: ");
                    int typeChoice = Integer.parseInt(userInput.nextLine());
                    MembershipType selectedType;
                    switch (typeChoice) {
                        case 1:
                            selectedType = MembershipType.BASIC;
                            break;
                        case 2:
                            selectedType = MembershipType.GOLD;
                            break;
                        case 3:
                            selectedType = MembershipType.PREMIUM;
                            break;
                        default:
                            System.out.println("Invalid choice, setting to BASIC");
                            selectedType = MembershipType.BASIC;
                            break;
                    }
                    myGym.registration(new Client(clientsName , clientsId , selectedType , balance));
                    break;

                case 2:

                    System.out.print("Please enter your name: ");
                    String trainersName = userInput.nextLine();

                    System.out.print("Please enter your id: ");
                    String trainersId = userInput.nextLine();

                    System.out.print("Please enter your hourly rate: ");
                    double trainersHourlyRate = Double.parseDouble(userInput.nextLine());

                    System.out.println("Please choose your membership type: ");
                    System.out.println("YOGA | CROSSFIT | POWERLIFTING | CARDIO" );
                    System.out.print("Your choice: ");
                    String type = userInput.nextLine().toUpperCase();
                    TrainingType trainersSelectedType = TrainingType.CARDIO ;
                    switch (type){
                        case "YOGA": trainersSelectedType = TrainingType.YOGA; break;
                        case "CROSSFIT": trainersSelectedType = TrainingType.CARDIO; break;
                        case "POWERLIFTING": trainersSelectedType = TrainingType.POWERLIFTING; break;
                        case "CARDIO": trainersSelectedType = TrainingType.CARDIO; break;
                    }

                    System.out.println("Is VIP?");
                    boolean isVip = Boolean.parseBoolean(userInput.nextLine());
                    String status = isVip ? "VIP" : "Standard Coach";
                    System.out.printf("Your status %b\n",status);
                    myGym.hireCoach(new Trainer(trainersName , trainersId , trainersSelectedType ,isVip, trainersHourlyRate));
                    break;

                case 3:
                    myGym.showAllMembers();
                    break;

                case 4:
                    System.out.print("Enter Client ID: ");
                    String clientId = userInput.nextLine();
                    System.out.print("Enter Coach ID: ");
                    String trainerId = userInput.nextLine();

                    myGym.sessionBooking(clientId, trainerId);
                    break;

                case 5:
                    System.out.print("Please enter your client Id: ");
                    String findClientId = userInput.nextLine();

                    Client clientToPay = myGym.findClient(findClientId);

                    if (clientToPay != null){
                        System.out.print("Enter amount to top up: ");
                        double amount = Double.parseDouble(userInput.nextLine());

                        clientToPay.deductBalance(amount);
                        System.out.printf("Success! Your balance for %s is %.2f\n", clientToPay.getName() , clientToPay.getBalance() );
                    }else {
                        System.out.printf("Error: Client with this %sID does not exist\n", clientToPay.getId());
                    }
                    break;

                case 6:
                    System.out.println("Exiting... Have a great workout!");
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }
}