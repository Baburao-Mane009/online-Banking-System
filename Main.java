import java.util.*;

public class Main {
    private static AccountDAO accountDAO = new AccountDAO();
    private static BankServices bankServices = new BankServices();
     private static AdminDAO adminDAO = new AdminDAO();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("____online Bankinf system_____");
            System.out.println(" 1.create Account");
            System.out.println("2.Login Into Account");
            System.out.println("3.Admin Login");
            System.out.println("4.exist");
            System.out.println("choice");
            int ch = Integer.parseInt(sc.nextLine());
            try {
                if (ch == 1) {
                    System.out.println("Enter your name");
                    String name = sc.nextLine();
                    System.out.println("Set your pin");
                    int pin = Integer.parseInt(sc.nextLine());
                    System.out.println("deposite your initial deposite");
                    double amt = Double.parseDouble(sc.nextLine());
                    long acc = accountDAO.createAccount(name, pin, amt);
                    System.out.println("account is created sucessfully" + acc);

                } else if (ch == 2) {
                    System.out.println("Enter you account number");
                    long accNo = Long.parseLong(sc.nextLine());
                    System.out.println("Enter your pin");
                    int pin = Integer.parseInt(sc.nextLine());
                    boolean ok = accountDAO.authenticate(accNo, pin);
                    if (!ok) {
                        System.out.println("you failed sucessfully");
                    } else {
                        userMenu(sc, accNo);
                    }

                } else if (ch == 3) {
                    System.out.println("Enter Admin user name");
                    String p = sc.nextLine();
                    System.out.println("Enter your password");
                    String q = sc.nextLine();
                    if (adminDAO.authenticate(p, q)) {
                        adminDAO.adminMenu(sc);
                    } else {
                        System.out.println("invalid creaditional");
                    }
                } else if (ch == 4) {
                    System.out.print("bye");
                    break;
                }
            } catch (Exception e) {
                System.out.println("Exception is occured" + e.getMessage());
            }

        }
        sc.close();
    }

    public static void userMenu(Scanner sc, long accNo) {
         while(true){
        System.out.println("usermenu");
        System.out.println("1. check balance");
        System.out.println("2. deposite");
        System.out.println("3. withdraw");
        System.out.println("4.  transfer");
        System.out.println("5. view Transition history");
        System.out.println("6. exist");
        System.out.println("choice");
        int ch =Integer.parseInt(sc.nextLine());
        

         
        try{
            if(ch==1){
                double bal=accountDAO.getBalance(accNo);
                System.out.println("your current balance"+bal);
               

            }else if(ch==2){
                System.out.println("Enter amount to deposite");
                double amt =Double.parseDouble(sc.nextLine());
                bankServices.deposite(accNo, amt);
                System.out.println("amount is sucessfully deposited");
            }else if(ch==3){
                System.out.println("Enter amount to withdraw");
                double amt =Double.parseDouble(sc.nextLine());
                bankServices.withdraw(accNo, amt);
                System.out.println("Sucessfully withdraw");
            }else if(ch==4){
                 System.out.println("Enter account no to transfer");
                long accno= Long.parseLong(sc.nextLine());
                System.out.println("Enter amount to transfer");
                double amt =Double.parseDouble(sc.nextLine());
               
                bankServices.transfer(accNo, accno, amt);
            }else if(ch==5){
                TransactionViewer.printTransactions(accNo);
            }else if(ch==6){
                System.out.print("bye");
                break;
            }else{
                System.out.println("Invalid choice");
            }
        } catch(Exception e){
            System.out.println("exception occured "+e.getMessage());
        }
    }
}
}