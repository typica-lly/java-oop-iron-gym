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
    private static int idCounterC = 1001;
    private MembershipType membershipType;
    private double balance;
    private ArrayList<TrainingType> completedTrainings = new ArrayList<>();
    public Client(String name ,
                  MembershipType membershipType,
                  double balance){
        super(name, "C-" + idCounterC);
        this.membershipType = membershipType;
        this.balance = balance;
        idCounterC++;
    }

    public boolean subscriptionLevel(int requiredPriority){
        return this.membershipType.getPriority() >= requiredPriority;
    }

    public void recordTraining(TrainingType type , Trainer trainer){
        completedTrainings.add(type);
        System.out.printf("Your Training Type - %s | Your trainer - %s\n",type.getTrainingType() , trainer.getName());
    }

    public void showTrainingHistory(){
        System.out.printf("--- Training History For %s ---\n", name);
        if (completedTrainings.isEmpty()) System.out.println("No trainings recorded yet!");
        else {
            for (int i = 0; i < completedTrainings.size(); i++) {
                System.out.printf("Completed trainings : %d , Training type: %s\n", (i+1), completedTrainings.get(i).getTrainingType());
            }
        }
    }

    public void deductBalance(double amount){
        this.balance -= amount;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(MembershipType membershipType){
        this.membershipType = membershipType;
    }

    @Override
    public void showInfo(){
        System.out.printf("Your Clients Name - %s\n " +
                        "Your Id - %s\n " +
                        "Your Membership Type - %s\n " +
                        "Your balance - %.2f\n",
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
    private static int idCounterT = 7001;
    private TrainingType specialization;
    private boolean isVip;
    private double hourlyRate;
    public Trainer(String name ,
                   TrainingType specialization,
                   boolean isVip ,
                   double hourlyRate){
        super(name, "T-" + idCounterT);
        this.specialization = specialization;
        this.isVip = isVip;
        this.hourlyRate = hourlyRate;
        idCounterT++;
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
            System.out.printf("Access Denied: Coach: %s is VIP. Please upgrade your membership to Premium\n", trainer.getName());
            return false;
        }

        double price = trainer.getHourlyRate();
        if (client.getBalance() >= price){
            client.deductBalance(price);
            client.recordTraining(trainer.getSpecialization(), trainer);
            System.out.printf("Success! Training booked with: %s. Training cost: %.2f. New balance: %.2f\n", trainer.getName(), price, client.getBalance());
            return true;
        }else {
            System.out.printf("Denied: Insufficient funds. Training cost: %.2f. Your balance: %.2f\n",price , client.getBalance());
            return false;
        }
    }

    public void showAllClients(){
        System.out.printf("--- Clients of %s ---\n", gymName);
        for (Client c : clients) c.showInfo();


    }

    public void showAllTrainers(){
        System.out.printf("--- Trainers of %s ---\n", gymName);
        for (Trainer t : trainers) t.showInfo();
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner userInput = new Scanner(System.in);
        Gym myGym = new Gym("Iron Gym");

        int choice = 0;
        while (choice != 8) {
            System.out.println("\n--- Gym Management System ---");
            System.out.println("1. Register New Client");
            System.out.println("2. Hire New Coach");
            System.out.println("3. Show All Members");
            System.out.println("4. Book Training Session");
            System.out.println("5. Top up Client Balance");
            System.out.println("6. Show Training History");
            System.out.println("7. Change your membership");
            System.out.println("8. Exit");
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

                    System.out.print("Please enter your balance: ");
                    double balance = Double.parseDouble(userInput.nextLine());

                    System.out.println("Please choose your Membership Type: ");
                    System.out.println("1-BASIC | 2-GOLD | 3-PREMIUM");
                    System.out.print("Your choice: ");
                    String typeChoice = userInput.nextLine().trim();
                    MembershipType selectedType;
                    switch (typeChoice) {
                        case "1":
                        case "Basic":
                            selectedType = MembershipType.BASIC;
                            break;
                        case "2":
                        case "Gold":
                            selectedType = MembershipType.GOLD;
                            break;
                        case "3":
                        case "Premium":
                            selectedType = MembershipType.PREMIUM;
                            break;
                        default:
                            System.out.println("Invalid choice, setting to BASIC");
                            selectedType = MembershipType.BASIC;
                            break;
                    }
                    Client newClient = new Client(clientsName, selectedType , balance);
                    myGym.registration(newClient);
                    System.out.println("Registration is successfully! Your System ID is: " + newClient.getId());
                    break;

                case 2:

                    System.out.print("Please enter your name: ");
                    String trainersName = userInput.nextLine();

                    System.out.print("Please enter your hourly rate: ");
                    double trainersHourlyRate = Double.parseDouble(userInput.nextLine());

                    System.out.println("Please choose your membership type: ");
                    System.out.println("YOGA | CROSSFIT | POWERLIFTING | CARDIO" );
                    System.out.print("Your choice: ");
                    String type = userInput.nextLine().toUpperCase().trim();
                    TrainingType trainersSelectedType = TrainingType.CARDIO;
                    switch (type){
                        case "YOGA":
                        case "1":
                            trainersSelectedType = TrainingType.YOGA;
                            System.out.println("Selected YOGA");
                            break;
                        case "CROSSFIT":
                        case "2":
                            trainersSelectedType = TrainingType.CARDIO;
                            System.out.println("Selected CARDIO");
                            break;
                        case "POWERLIFTING":
                        case "3":
                            trainersSelectedType = TrainingType.POWERLIFTING;
                            System.out.println("Selected POWERLIFTING");
                            break;
                        case "CARDIO":
                        case "4":
                            trainersSelectedType = TrainingType.CARDIO;
                            System.out.println("Selected CARDIO");
                            break;
                    }


                    System.out.print("Is VIP?(Yes or No): ");
                    String vipInput = userInput.nextLine().trim();

                    boolean isVip = vipInput.equalsIgnoreCase("yes");
                    String status = isVip ? "VIP" : "Standard Coach";
                    System.out.printf("Your status %b\n",status);
                    Trainer newTrainer = new Trainer(trainersName , trainersSelectedType ,isVip, trainersHourlyRate);
                    myGym.hireCoach(newTrainer);
                    System.out.println("Registration is successfully! Your System ID is: " + newTrainer.getId());
                    break;

                case 3:
                    System.out.println("--Please select an option--");
                    System.out.println("1: Clients | 2: Trainers");
                    System.out.print("Your choice: ");
                    int clientOrTrainer = Integer.parseInt(userInput.nextLine());
                    switch (clientOrTrainer){
                        case 1:
                            myGym.showAllClients();
                            break;
                        case 2:
                            myGym.showAllTrainers();
                            break;
                    }
                    break;

                case 4:
                    System.out.print("Enter your client ID: ");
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
                    System.out.print("Enter Clients ID to see history: ");
                    String historyId = userInput.nextLine();
                    Client historyClient = myGym.findClient(historyId);
                    if (historyClient != null) historyClient.showTrainingHistory();
                    else System.out.println("Client not found!");
                    break;
                case 7:
                    System.out.print("Enter clients Id to change membership: ");
                    String idToChange = userInput.nextLine().trim();
                    Client tragetClient = myGym.findClient(idToChange);

                    if (tragetClient != null){
                        System.out.println("Current membership " + tragetClient.getMembershipType());
                        System.out.println("Choose new Membership type");
                        System.out.println("1- Basic | 2- Gold | 3- Premium");
                        System.out.print("Your choice: ");
                        String newChoice = userInput.nextLine().trim();
                        MembershipType newType = null;

                        switch (newChoice) {
                            case "1": newType = MembershipType.BASIC;
                                break;
                            case "2": newType = MembershipType.GOLD;
                                break;
                            case "3": newType = MembershipType.PREMIUM;
                                break;
                            default:
                                System.out.println("Invalid choice. Operation canceled");
                        }

                        if (newType != null){
                            tragetClient.setMembershipType(newType);
                            System.out.printf("Success! Client %s now has %s membership.\n",
                                    tragetClient.getName() ,
                                    newType);
                        }else {
                            System.out.printf("Client with %sID to change not found!", idToChange );
                        }
                        break;
                    }
                case 8:
                    System.out.println("Exiting... Have a great workout!");
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }
}