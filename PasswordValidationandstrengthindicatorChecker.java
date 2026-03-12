import java.util.*;
import java.io.*;
import java.util.Base64;

public class PasswordValidationandstrengthindicatorChecker {

    static Scanner sc = new Scanner(System.in);
    static final String FILE = "vault.txt";
    static final String MASTER = "1234";

    static int failedAttempts = 0;

    public static void main(String[] args) {

        while(true){

            System.out.println("\n===== PASSWORD SECURITY SYSTEM =====");
            System.out.println("1. Check Password Strength");
            System.out.println("2. Generate Password");
            System.out.println("3. Save Password");
            System.out.println("4. Open Vault");
            System.out.println("5. Exit");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch(choice){

                case 1: checkPassword(); break;
                case 2: generatePassword(); break;
                case 3: savePassword(); break;
                case 4: openVault(); break;
                case 5: System.exit(0);
            }
        }
    }

    // =============================
    // Password Strength + Confirm
    // =============================

    static void checkPassword(){

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        System.out.print("Re-enter Password: ");
        String confirm = sc.nextLine();

        if(!password.equals(confirm)){
            System.out.println("Passwords do NOT match.");
            return;
        }

        int score = analyzePassword(password);

        System.out.println("\nRules:");

        System.out.println((password.length()>=8?"PASS":"FAIL")+" - Minimum 8 characters");
        System.out.println((password.matches(".*[A-Z].*")?"PASS":"FAIL")+" - Uppercase letter");
        System.out.println((password.matches(".*[a-z].*")?"PASS":"FAIL")+" - Lowercase letter");
        System.out.println((password.matches(".*[0-9].*")?"PASS":"FAIL")+" - Number");
        System.out.println((password.matches(".*[^A-Za-z0-9].*")?"PASS":"FAIL")+" - Special character");

        showStrengthMeter(score);

        System.out.println("Estimated crack time: "+estimateCrackTime(password));
    }

    // =============================
    // Strength Algorithm
    // =============================

    static int analyzePassword(String password){

        int score=0;

        if(password.length()>=8)score++;
        if(password.length()>=12)score++;
        if(password.matches(".*[A-Z].*"))score++;
        if(password.matches(".*[a-z].*"))score++;
        if(password.matches(".*[0-9].*"))score++;
        if(password.matches(".*[^A-Za-z0-9].*"))score++;

        HashSet<Character> unique = new HashSet<>();

        for(char c:password.toCharArray())
            unique.add(c);

        if(unique.size()>6)
            score++;

        return score;
    }

    // =============================
    // Strength Meter
    // =============================

    static void showStrengthMeter(int score){

        int percent = (score*100)/7;

        System.out.print("Strength Meter: [");

        int bars = percent/10;

        for(int i=0;i<10;i++){
            if(i<bars)
                System.out.print("#");
            else
                System.out.print(".");
        }

        System.out.println("] "+percent+"%");

        if(score<=2)
            System.out.println("Strength: WEAK");
        else if(score<=4)
            System.out.println("Strength: MEDIUM");
        else
            System.out.println("Strength: STRONG");
    }

    // =============================
    // Crack Time Estimation
    // =============================

    static String estimateCrackTime(String password){

        int charset=0;

        if(password.matches(".*[a-z].*"))charset+=26;
        if(password.matches(".*[A-Z].*"))charset+=26;
        if(password.matches(".*[0-9].*"))charset+=10;
        if(password.matches(".*[^A-Za-z0-9].*"))charset+=32;

        if(charset==0)
            return "instantly";

        double guesses = Math.pow(charset,password.length());
        double seconds = guesses/1000000000;

        if(seconds<1) return "instantly";
        if(seconds<60) return (int)seconds+" seconds";
        if(seconds<3600) return (int)(seconds/60)+" minutes";
        if(seconds<86400) return (int)(seconds/3600)+" hours";
        if(seconds<31536000) return (int)(seconds/86400)+" days";

        return (int)(seconds/31536000)+" years";
    }

    // =============================
    // Password Generator
    // =============================

    static void generatePassword(){

        String chars="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";

        Random r = new Random();
        StringBuilder password = new StringBuilder();

        for(int i=0;i<14;i++)
            password.append(chars.charAt(r.nextInt(chars.length())));

        System.out.println("Generated Password: "+password);
    }

    // =============================
    // Save Password
    // =============================

    static void savePassword(){

        System.out.print("Enter account name: ");
        String account = sc.nextLine();

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        String encoded = Base64.getEncoder().encodeToString(password.getBytes());

        try{

            FileWriter fw = new FileWriter(FILE,true);
            fw.write(account+","+encoded+"\n");
            fw.close();

            System.out.println("Password saved!");

        }catch(Exception e){
            System.out.println("Error saving password.");
        }
    }

    // =============================
    // Open Vault with Security Lock
    // =============================

    static void openVault(){

        if(failedAttempts>=3){
            System.out.println("Too many failed attempts. System locked for 30 seconds.");
            try{
                Thread.sleep(30000);
            }catch(Exception e){}
            failedAttempts=0;
        }

        System.out.print("Enter Master Password: ");
        String mp = sc.nextLine();

        if(!mp.equals(MASTER)){
            failedAttempts++;
            System.out.println("Wrong Password! Attempts left: "+(3-failedAttempts));
            return;
        }

        failedAttempts=0;

        while(true){

            System.out.println("\n===== VAULT MENU =====");
            System.out.println("1. View All");
            System.out.println("2. Search");
            System.out.println("3. Delete Entry");
            System.out.println("4. Back");

            int c = sc.nextInt();
            sc.nextLine();

            switch(c){

                case 1: viewVault(); break;
                case 2: searchVault(); break;
                case 3: deleteEntry(); break;
                case 4: return;
            }
        }
    }

    // =============================
    // View Vault
    // =============================

    static void viewVault(){

        try{

            BufferedReader br = new BufferedReader(new FileReader(FILE));
            String line;

            while((line=br.readLine())!=null){

                String[] data = line.split(",");
                String pass = new String(Base64.getDecoder().decode(data[1]));

                System.out.println(data[0]+" : "+pass);
            }

            br.close();

        }catch(Exception e){
            System.out.println("Vault empty.");
        }
    }

    // =============================
    // Search Password
    // =============================

    static void searchVault(){

        System.out.print("Enter account to search: ");
        String key = sc.nextLine();

        try{

            BufferedReader br = new BufferedReader(new FileReader(FILE));
            String line;

            while((line=br.readLine())!=null){

                String[] data = line.split(",");

                if(data[0].equalsIgnoreCase(key)){

                    String pass = new String(Base64.getDecoder().decode(data[1]));
                    System.out.println("Found: "+data[0]+" : "+pass);
                    br.close();
                    return;
                }
            }

            br.close();
            System.out.println("Account not found.");

        }catch(Exception e){
            System.out.println("Vault empty.");
        }
    }

    // =============================
    // Delete Entry
    // =============================

    static void deleteEntry(){

        System.out.print("Enter account to delete: ");
        String key = sc.nextLine();

        try{

            File input = new File(FILE);
            File temp = new File("temp.txt");

            BufferedReader br = new BufferedReader(new FileReader(input));
            PrintWriter pw = new PrintWriter(new FileWriter(temp));

            String line;

            while((line=br.readLine())!=null){

                if(!line.startsWith(key+","))
                    pw.println(line);
            }

            br.close();
            pw.close();

            input.delete();
            temp.renameTo(input);

            System.out.println("Entry deleted.");

        }catch(Exception e){
            System.out.println("Error deleting entry.");
        }
    }
}
//OneDrive\Desktop\PasswordValidationandstrengthindicatorChecker1
//PasswordValidationandstrengthindicatorChecker