package vault;
import java.util.Scanner;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.Exception;
import java.util.InputMismatchException;
import java.util.ArrayList;
import java.util.Date;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.text.ParseException;

class Vault{
        public static final String BLACK = "\u001B[30m";
        public static final String RED = "\u001B[31m";
        public static final String GREEN = "\u001B[32m";
        public static final String YELLOW = "\u001B[33m";
        public static final String BLUE = "\u001B[34m";
        public static final String MAGNETA = "\u001B[35m";
        public static final String CYAN = "\u001B[36m";
        public static final String WHITE = "\u001B[37m";
  ArrayList<User> userList=new ArrayList<>();
    File userData=new File("userData.txt");
    File customerFolder=new File("Customers");
    File audit=new File("audit.txt");
    File[] customerFileArray;
    ArrayList<Customer> customerList=new ArrayList<>();
    ArrayList<Audit> auditList=new ArrayList<>();
    Vault(){
        start();
        userList.trimToSize();
        customerList.trimToSize();
    }
    void viewAllUser(){
        for(int i=0;i<userList.size();i++){
            System.out.print((i+1)+". ");
            userList.get(i).display();
        }
    }
    boolean userNameExist(String name){
        for(int i=0;i<userList.size();i++){
            if(userList.get(i).userName.equals(name)){
                return true;
            }
        }
        return false;
    }
    int login(String userName,String password){
        for(int i=0;i<userList.size();i++){
            if(userList.get(i).userName.equals(userName) && userList.get(i).password.equals(password)){
                return i;
            }
        }
        return -1;
    }
    void addUser(User u){
        userList.add(u);
    }
    void addCustomer(Customer c){
        customerList.add(c);
    }
    int findCustomerIndex(int loginId){
        for(int i=0;i<customerList.size();i++){
            if(customerList.get(i).id==loginId){
                return i;
            }
        }
        return -1;
    }
    int findCustomerIndex(String userName){
        userName=userName.toLowerCase();
        for(int i=0;i<customerList.size();i++){
            if(customerList.get(i).userName.equals(userName)){
                return i;
            }
        }
        return -1;
    }
    boolean isUserEmpty(){
        return userList.size()==0;
    }
    void addAudit(String action,int id){
        auditList.add(new Audit(action,new Date(),id));
    }
    void viewAudit(){
        for(int i=auditList.size()-15;i<auditList.size();i++){
            auditList.get(i).display();
        }
    }
    void start(){
        try{
            if(userData.exists()){
                FileReader userfr=new FileReader("userData.txt");
                BufferedReader userbr=new BufferedReader(userfr);
                String line=userbr.readLine();;
                while(line!=null){
                    String[] arr=line.split(",");
                    addUser(new User(arr[0],arr[1],arr[2],Integer.parseInt(arr[3]),Boolean.parseBoolean(arr[4])));
                    line=userbr.readLine();
                }
            }
            else{
                userData.createNewFile();
            }
            if(audit.exists()){
                BufferedReader auditBr=new BufferedReader(new FileReader("audit.txt"));
                String line=auditBr.readLine();
                while(line!=null){
                    String[] arr=line.split(",");
                    try{
                        SimpleDateFormat formater=new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
                        auditList.add(new Audit(arr[0],formater.parse(arr[1]),Integer.parseInt(arr[2])));
                        line=auditBr.readLine();
                    }catch(Exception e){
                        System.out.println(e.getMessage());
                    }
                }
            }
            else{
                audit.createNewFile();
            }
            if(customerFolder.exists()){
                customerFileArray=customerFolder.listFiles();
                for(File files:customerFileArray){
                    File ownApp=new File(files,"ownApplication.txt");
                    File trash=new File(files,"trash.txt");
                    BufferedReader appbr=new BufferedReader(new FileReader(ownApp));
                    String line=appbr.readLine();
                    String[] cusDetail=line.split(",");
                    try{
                        SimpleDateFormat format=new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
                        Date dob=format.parse(cusDetail[4]);
                        Date createdDate=format.parse(cusDetail[5]);
                        addCustomer(new Customer(cusDetail[0],cusDetail[1],cusDetail[2],Integer.parseInt(cusDetail[3]),dob,createdDate,new BigInteger(cusDetail[6]),new BigInteger(cusDetail[7]),new BigInteger(cusDetail[8])));
                    }catch(Exception e){
                        System.out.println(e.getMessage());
                    }
                    line=appbr.readLine();
                    while(line!=null){
                        String[] arr=line.split(",");
                    try{
                        SimpleDateFormat format=new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
                        Date createdDate=format.parse(arr[3]);
                        ArrayList<String> sharedList=new ArrayList<String>();
                        if(arr.length>7){
                        String[] forSharedList=arr[7].split("\\.");
                        for(int i=0;i<forSharedList.length;i++){
                            sharedList.add(forSharedList[i]);
                        }
                        }
                        if(Integer.parseInt(arr[5])==customerList.get(customerList.size()-1).id){
                            Application app=new Application(arr[0],arr[1],new BigInteger(arr[2]),createdDate,arr[4],Integer.parseInt(arr[5]),Boolean.parseBoolean(arr[6]),sharedList);
                        customerList.get(customerList.size()-1).addApplication(app);
                        }
                        else{
                        customerList.get(customerList.size()-1).sharedWithMe.add(new Application(arr[0],arr[1],new BigInteger(arr[2]),createdDate,arr[4],Integer.parseInt(arr[5]),Boolean.parseBoolean(arr[6]),sharedList));    
                        }
                    }catch(Exception e){
                        System.out.println(e.getMessage());
                    }
                    line=appbr.readLine();
                    }
                    appbr=new BufferedReader(new FileReader(trash));
                    line=appbr.readLine();
                    while(line!=null){
                        String[] arr=line.split(",");
                        try{
                        SimpleDateFormat format=new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy");
                            Date created=format.parse(arr[3]);
                            Date deleted=format.parse(arr[8]);
                        ArrayList<String> sharedList=new ArrayList<String>();
                            if(!arr[7].equals("")){
                            String[] forSharedList=arr[7].split("\\.");
                            for(int i=0;i<forSharedList.length;i++){
                            sharedList.add(forSharedList[i]);
                        }
                            }
                        customerList.get(customerList.size()-1).trash.addAccount(new deletedApplication(arr[0],arr[1],new BigInteger(arr[2]),created,arr[4],Integer.parseInt(arr[5]),Boolean.parseBoolean(arr[6]),sharedList,deleted,arr[8]));
                        line=appbr.readLine();
                        }catch(Exception e){
                            System.out.println(e.getMessage());
                        }
                    }
                }
            }
            else{
                customerFolder.mkdir();
            }
        }catch(IOException e){
            System.out.println(e.getMessage());
        }
    }
    void end(){
        userList.trimToSize();
        customerList.trimToSize();
        try{
            FileWriter userWriter=new FileWriter(userData,false);
            BufferedWriter userBuffer=new BufferedWriter(userWriter);
        for(int i=0;i<userList.size();i++){
            userBuffer.write(userList.get(i).name+","+userList.get(i).userName+","+userList.get(i).password+","+userList.get(i).id+","+userList.get(i).isAdmin+"\n");
        }
        userBuffer.close();
        BufferedWriter auditWr=new BufferedWriter(new FileWriter(audit,false));
        for(int i=0;i<auditList.size();i++){
            auditWr.write(auditList.get(i).action+","+auditList.get(i).dateOfAction+","+auditList.get(i).id+"\n");
        }
        auditWr.close();
        for(int i=0;i<customerList.size();i++){
        File folder=new File("Customers/"+customerList.get(i).id);  
        if(!folder.exists() || !folder.isDirectory()){
            folder.mkdir();
        }          
        File ownApplication=new File(folder+"/ownApplication.txt");
        File trash=new File(folder+"/trash.txt");
        if(!ownApplication.exists()){
                ownApplication.createNewFile();
            }
        if(!trash.exists()){
                trash.createNewFile();
            }
        BufferedWriter appBr=new BufferedWriter(new FileWriter(ownApplication,false));
        BufferedWriter trashBr=new BufferedWriter(new FileWriter(trash,false));
        appBr.write(customerList.get(i).name+","+customerList.get(i).userName+","+customerList.get(i).password+","+customerList.get(i).id+","+customerList.get(i).dob+","+customerList.get(i).createdDate+","+customerList.get(i).rsa.n+","+customerList.get(i).rsa.e+","+customerList.get(i).rsa.d+"\n");
           for(int j=0;j<customerList.get(i).ownApplication.size();j++){
            String shareList="";
            for(int k=0;k<customerList.get(i).ownApplication.get(j).sharedList.size();k++){
                shareList+=customerList.get(i).ownApplication.get(j).sharedList.get(k)+".";
            }
            appBr.write(customerList.get(i).ownApplication.get(j).applicationType+","+customerList.get(i).ownApplication.get(j).userName+","+customerList.get(i).ownApplication.get(j).encryptedPassword+","+customerList.get(i).ownApplication.get(j).createdDate+","+customerList.get(i).ownApplication.get(j).description+","+customerList.get(i).ownApplication.get(j).ownerId+","+customerList.get(i).ownApplication.get(j).isShared+","+shareList+"\n");
           }
           for(int j=0;j<customerList.get(i).sharedWithMe.size();j++){
            String shareList="";
            for(int k=0;k<customerList.get(i).sharedWithMe.get(j).sharedList.size();k++){
                shareList+=customerList.get(i).sharedWithMe.get(j).sharedList.get(k)+".";
            }
            appBr.write(customerList.get(i).sharedWithMe.get(j).applicationType+","+customerList.get(i).sharedWithMe.get(j).userName+","+customerList.get(i).sharedWithMe.get(j).encryptedPassword+","+customerList.get(i).sharedWithMe.get(j).createdDate+","+customerList.get(i).sharedWithMe.get(j).description+","+customerList.get(i).sharedWithMe.get(j).ownerId+","+customerList.get(i).sharedWithMe.get(j).isShared+","+shareList+"\n");
           }
           for(int j=0;j<customerList.get(i).trash.trashList.size();j++){
             String shareList="";
            for(int k=0;k<customerList.get(i).trash.trashList.get(j).sharedList.size();k++){
                shareList+=customerList.get(i).trash.trashList.get(j).sharedList.get(k)+".";
            }
            trashBr.write(customerList.get(i).trash.trashList.get(j).applicationType+","+customerList.get(i).trash.trashList.get(j).userName+","+customerList.get(i).trash.trashList.get(j).encryptedPassword+","+customerList.get(i).trash.trashList.get(j).createdDate+","+customerList.get(i).trash.trashList.get(j).description+","+customerList.get(i).trash.trashList.get(j).ownerId+","+customerList.get(i).trash.trashList.get(j).isShared+","+shareList+","+customerList.get(i).trash.trashList.get(j).dateOfDeletion+","+customerList.get(i).trash.trashList.get(j).comment+"\n");
           }
        appBr.close();
        trashBr.close();
        }
        }
        catch(IOException e){      
            System.out.println(e.getMessage());
    }
  

    }
 public static void main(String[] arr){
    Scanner sc=new Scanner(System.in);
    Vault zsVault=new Vault();
    System.out.println(MAGNETA+"-----------------------------------------------------------\n-------------Hii Welcome to ZS Password Manager------------\n-----------------------------------------------------------\n"+WHITE);
    boolean login=false;
    int loginId=0;
    try{
    System.out.println("1. Already a Customer? Login \t 2.SignUp \n\n------------Enter Your Option------------");
    int option=sc.nextInt();
    sc.nextLine();
    if(option==1){
        while(true){
        System.out.print("Enter Your User Name : ");
        String userName=sc.nextLine().toLowerCase();
        System.out.print("Enter your password : ");
        String password=sc.nextLine();
        loginId=zsVault.login(userName,password);
        if(zsVault.login(userName,password)!=-1){
            System.out.println(GREEN+"\nLogin Successfull Welcome : "+userName+"\n"+WHITE);
            login=true;
            break;
        }
           else{
            System.out.println(RED+"\n------Incorrect userName or password------------\nWant to retry y/n ??\n"+WHITE);
            char ans=sc.nextLine().toLowerCase().charAt(0);
            if(ans=='y'){
                continue;
            }
        }
            System.out.println(BLUE+"\n------No User Found with given Username SignUp ! y/n ??---------\n"+WHITE);
            char ans=sc.nextLine().toLowerCase().charAt(0);
            if(ans=='y'){
                option=2;
                break;
            }
           break;
        }
    }
     if(option==2){
        System.out.print("Enter your Name : ");
        String name=sc.nextLine();
        String userName="";
        do{
            System.out.print("Enter your userName : ");
            userName=sc.nextLine().toLowerCase();
            if(!zsVault.userNameExist(userName)){
                break;
            }
            System.out.println(RED+"/////////// UserName Already Exist ///////////"+WHITE);
        } while(true);
        String password="";
        do{
        System.out.print("Enter Your password : ");
        password=sc.nextLine();
        if(password.length()>7){
            break;
        }
        System.out.println(BLUE+"Password must be minimum 8 Digits"+WHITE);
        }while(true);
        int date=0;
        int month=0;
        int year=0;
        Date today=new Date();
        do{
        System.out.print("Enter your birth date : ");
        date=sc.nextInt();
        System.out.print("Enter your birth month : ");
        month=sc.nextInt();
        System.out.print("Enter your birth year : ");
        year=sc.nextInt();
        if(date> 0 && date<32 && month>0 && month <13 && year >0 && year<=today.getYear()+1900){
            if(year==today.getYear()+1900){
                if(month<(today.getMonth()-1) && date<today.getDate()){
                    break;
                }
            }
            break;
        }
        System.out.println(RED+"////////////Invalid date/////////////"+WHITE);
        }while(true);
        System.out.println(GREEN+"......Creating Account ............"+WHITE);
        zsVault.addUser(new User(name,userName,password,zsVault.userList.size()));
        zsVault.addCustomer(new Customer(zsVault.userList.get(zsVault.userList.size()-1),new Date((year-1900),(month-1),date),new Date(),new RSA()));
        login=true;
        loginId=(zsVault.userList.size()-1);
    }
    else if(option!=1 && option!=2){
        System.out.println(RED+"///////////Invalid Option//////////////"+WHITE);
    }
    if(login){
        zsVault.addAudit("login",loginId);
        if((zsVault.userList.get(loginId).isAdmin)){
           System.out.println(MAGNETA+"Welcome Admin "+zsVault.userList.get(loginId).name+WHITE);
           option=0;
           while(option!=4){
            System.out.println("1.View All Users \n2.View the log\n3.Add Admin\n4.Exit\nEnter your option");
            option=sc.nextInt();
            if(option==1){
                zsVault.addAudit("View ALl Account",loginId);
                if(!zsVault.isUserEmpty()){
                zsVault.viewAllUser();
                }
                else{
                    System.out.println(CYAN+"---------- User List is empty ------------"+WHITE);
                }
            }
            else if(option==2){
            zsVault.viewAudit();
            System.out.println(BLUE+"--------- End ---------"+WHITE);
            }
            else if(option==3){
                sc.nextLine();
                System.out.print("Enter the admin name : ");
                String name=sc.nextLine();
                String userName="";
                do{
                System.out.print("Enter admin User name : ");
                userName=sc.nextLine().toLowerCase();
                if(!zsVault.userNameExist(userName)){
                    break;
                }
                System.out.println(RED+"///////////UserName Already exist/////////////"+WHITE);
                } while(true);
                System.out.print("Enter the password : ");
                String password=sc.nextLine();
                zsVault.addUser(new User(name,userName,password,zsVault.userList.size()));
                zsVault.userList.get(zsVault.userList.size()-1).isAdmin=true;
                zsVault.addAudit("New Admin added ",loginId);
                System.out.println(GREEN+"--------Admin added successfully --------------\n"+WHITE);
            }
            else if(option!=4){
                System.out.println(RED+"/////////////////Invalid option/////////////////"+WHITE);
            }
           }
        }
        else{
            int customerIndex=zsVault.findCustomerIndex(zsVault.userList.get(loginId).id);
            System.out.println(MAGNETA+"======Welcome Customer "+zsVault.customerList.get(customerIndex).name+" ========="+WHITE);
            option=0;
            while(option!=7){
                System.out.print("1.Applications\n2.Share\n3.View Shared List\n4.View shared with me List\n5.Trash\n6.Update Profie\n7.Exit\nEnter Your Option : ");
                option=sc.nextInt();
                sc.nextLine();
                if(option==1){
                  
                        int subOption=0;
                    while(subOption!=7){
                        System.out.print("1.Search a Application\n2.ViewAllApplication\n3.View password\n4.Add application\n5.Delete Application\n6.Update Application\n7.Get Back\n\nEnter your option : ");
                        subOption=sc.nextInt();
                        sc.nextLine();
                        System.out.println("\n\n");
                        if(subOption==1){
                              if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                            System.out.print("\nEnter the Application you want to search : ");
                            String application=sc.nextLine().toLowerCase();
                            int result=zsVault.customerList.get(customerIndex).search(application);
                            zsVault.addAudit("Search",loginId);
                            if(result!=-1){
                                System.out.println(GREEN+"----------Yes You have the application-----------\nWant to view it y/n  ??"+WHITE);
                                char choice=sc.nextLine().toLowerCase().charAt(0);
                                if(choice=='y'){
                                    zsVault.customerList.get(customerIndex).ownApplication.get(result).display();
                                    System.out.println("\n");
                                    zsVault.addAudit("Viewed Application ",loginId);
                                }
                            }
                            else{
                                System.out.println(RED+"\n///////////  You don't have "+application+"!  ///////////\n"+WHITE);
                            }
                             }
                else{
                    System.out.println(CYAN+"------------ Application List is Empty -------------\n"+CYAN);
                }
                        }
                        else if(subOption==2){
                              if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                            System.out.println("\n\n");
                            zsVault.customerList.get(customerIndex).viewAllApplication();
                            zsVault.addAudit("Viewed All applications ",loginId);
                            System.out.println(BLUE+"\n------------End------------\n"+WHITE);
                             }
                else{
                    System.out.println(CYAN+"------------ Application List is Empty -------------\n"+WHITE);
                }
                        }
                         else if(subOption==3){
                              if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                            System.out.println("\n");
                            zsVault.customerList.get(customerIndex).viewAllApplicationShort();
                            System.out.println("\n");
                            System.out.print("Enter the index you want to see password : ");
                            int index=(sc.nextInt()-1);                        
                            if(index>-1 && index<zsVault.customerList.get(customerIndex).ownApplication.size()){
                                int attempt=0;
                                sc.nextLine();
                                while(attempt<3){
                                    System.out.println("\n");
                                    System.out.print("Enter your vault password to see password : ");
                                    String password=sc.nextLine();
                                    attempt++;
                                    if(password.equals(zsVault.customerList.get(customerIndex).password)){
                                        zsVault.customerList.get(customerIndex).viewPassword(index);
                                        zsVault.addAudit(" Viewed password ",loginId);
                                        System.out.println("\n");
                                        break;
                                    }
                                    else{
                                        System.out.println(RED+"\n------------Invalid vault password--------------\n"+WHITE);
                                    }
                                }
                                if(attempt>3){
                                System.out.println(RED+"\n++++++ MAX ATTEMPT REACHED YOUR ARE LOGGED OUT +++++++++\n"+WHITE);
                                option=7;
                                }
                            }
                            else{
                                System.out.println(RED+"\n//////////   Invalid Index   //////////////\n"+WHITE);
                            }
                             }
                else{
                    System.out.println(CYAN+"------------ Application List is Empty -------------\n"+WHITE);
                }
                        }
                        else if(subOption==4){
                            System.out.println("\n");
                            System.out.print("Enter the application Name : ");
                            String appName=sc.nextLine().toLowerCase();
                            System.out.print("Enter the userName : ");
                            String userName=sc.nextLine();
                            String password="";
                            do{
                                System.out.print("Enter the password : ");
                                password=sc.nextLine();
                                if(password.length()>7){
                                    break;
                                }
                                System.out.println(BLUE+"---------Password should have 8 characters -----------"+WHITE);
                            }while(true);
                            System.out.print("Enter description : ");
                            String description=sc.nextLine();
                            zsVault.customerList.get(customerIndex).addApplication(new Application(appName,userName,zsVault.customerList.get(customerIndex).rsa.encrypt(password),new Date(),description,zsVault.customerList.get(customerIndex).id));
                            zsVault.addAudit("Added application",loginId);
                            System.out.println(GREEN+"------------Application added successfully --------------\n"+WHITE);
                        }
                        else if(subOption==5){
                              if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                            System.out.println("\n");
                            if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                                zsVault.customerList.get(customerIndex).viewAllApplicationShort();
                                System.out.print("Enter the index you want to delete : ");
                                int index=(sc.nextInt()-1);
                                sc.nextLine();
                                if(index>-1 && index<zsVault.customerList.get(customerIndex).ownApplication.size()){
                                    System.out.println("---------Type the reason you want to delete----------");
                                    String reason=sc.nextLine();
                                    zsVault.customerList.get(customerIndex).deleteAccount(index,reason);
                                    zsVault.addAudit("Deleted application ",loginId);
                                    System.out.println(GREEN+"-------- Application deleted successfully --------------\n"+WHITE);
                                }
                                else{
                                    System.out.println(RED+"////////////Invalid Index for deleting//////////////\n"+WHITE);
                                }
                            }
                            else{
                                System.out.println(CYAN+"------------ Application List is Empty -------------\n"+WHITE);
                            }
                             }
                else{
                    System.out.println(CYAN+"------------ Application List is Empty -------------\n"+WHITE);
                }
                        }
                        else if(subOption==6){
                              if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                        int attempt=0;
                        System.out.println("\n");
                        while(attempt<3){
                        System.out.println("Enter you vault password to update");
                        String password=sc.nextLine();
                        attempt++;
                        if(zsVault.customerList.get(customerIndex).password.equals(password)){
                            zsVault.addAudit("Entered Application Update module ",loginId);
                                if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                                    zsVault.customerList.get(customerIndex).viewAllApplicationShort();
                                    System.out.print("Enter the application no you want to edit :");
                                    int appIndex=(sc.nextInt()-1);
                                    if(appIndex>-1 && appIndex<zsVault.customerList.get(customerIndex).ownApplication.size()){
                                    System.out.println("You want to Edit \n1.application Name 2.UserName 3.Password");
                                    int choice=sc.nextInt();
                                    sc.nextLine();
                                    if(choice==1){
                                        System.out.print("Enter the new application name : ");
                                         String applicationName=sc.nextLine().toLowerCase();
                                        zsVault.customerList.get(customerIndex).ownApplication.get(appIndex).updateApplicationName(applicationName);
                                        System.out.println(GREEN+"-------Updated successfully--------\n"+WHITE);
                                        zsVault.addAudit("Updated application name ",loginId);
                                    }
                                    else if(choice==2){
                                        System.out.print("Enter the new userName : ");
                                        String userName=sc.nextLine();
                                        zsVault.customerList.get(customerIndex).ownApplication.get(appIndex).updateUserName(userName);
                                        System.out.println(GREEN+"----------Updated successfully----------\n"+WHITE);
                                        zsVault.addAudit("Updated application userName ",loginId);
                                    }
                                    else if(choice==3){
                                        System.out.print("Enter the new password : ");
                                        String newPassword=sc.nextLine();
                                        zsVault.customerList.get(customerIndex).ownApplication.get(appIndex).updatePassword(zsVault.customerList.get(customerIndex).rsa.encrypt(newPassword));
                                        System.out.println(GREEN+"----------Updated successfully-----------\n"+WHITE);
                                        zsVault.addAudit("Updated application password ",loginId);
                                    }
                                    else{
                                        System.out.println(RED+"----- Invalid Choice ---------\n"+WHITE);
                                    }
                                    }
                                    else{
                                        System.out.println(RED+"---------- Invalid application Index ---------\n"+WHITE);
                                    }
                                }
                                else{
                                    System.out.println(CYAN+"------------ You application list is empty -----------\n"+WHITE);
                                }
                            break;
                        
                         }
                    }
                    if(attempt>3){
                        System.out.println(RED+"\n++++++++++++++++++++ MAX ATTEMPT REACHED ++++++++++++++++++\n");
                        System.out.println("\n---------- YOU ARE LOGGED OUT --------------\n"+WHITE);
                        option=7;
                    } 
                    }
                else{
                    System.out.println(CYAN+"------------ Application List is Empty -------------\n"+WHITE);
                    break;
                }         
                }
                else if(subOption!=7){
                    System.out.println(RED+"------- Invalid Choice ------------\n"+WHITE);
                }
                    }   

               
            }
            else if(option==2){
                if(!zsVault.customerList.get(customerIndex).isApplicationEmpty()){
                    System.out.println("\n");
                    System.out.print("Enter the customer userName you want to share with : ");
                    String  cusName=sc.nextLine().toLowerCase();
                    int cusIndex=zsVault.findCustomerIndex(cusName);
                    if((cusIndex!=-1 )&& cusIndex!=customerIndex){
                        zsVault.customerList.get(customerIndex).viewAllApplicationShort();
                        System.out.print("Enter the index of application you want to share : ");
                        int appIndex=(sc.nextInt()-1);
                         if(appIndex>-1 && appIndex<zsVault.customerList.get(customerIndex).ownApplication.size()){
                            zsVault.customerList.get(customerIndex).ownApplication.get(appIndex).isShared=true;
                            zsVault.customerList.get(customerIndex).share(zsVault.customerList.get(cusIndex),appIndex);
                            zsVault.addAudit("Shared application ",loginId);
                            System.out.println(GREEN+"------------ Application shared successfully --------------\n"+WHITE);
                        }
                        else{
                            System.out.println(RED+"/////////// Invaid application index number ////////////\n"+WHITE);
                        }
                    }                   
                    else{
                        System.out.println(BLUE+"///////////  User "+cusName+" doesn't Exist  //////////////////\n"+WHITE);
                    }
                  }
                else{
                    System.out.println(CYAN+"------------ Application List is Empty -------------\n"+WHITE);
                    break;
                }  
                }
                else if(option==3){
                    System.out.println("\n");
                    zsVault.customerList.get(customerIndex).viewSharedByMe();
                    zsVault.addAudit("Viewed shared by me list ",loginId);
                    System.out.println("\n");
                }
                else if(option==4){
                    System.out.println("\n");
                    if(zsVault.customerList.get(customerIndex).sharedWithMe.size()>0){
                    zsVault.customerList.get(customerIndex).viewSharedWithMe();
                    zsVault.addAudit("Viewed Shared with me list",loginId);
                    System.out.println("\n");
                    }
                    else{
                        System.out.println(BLUE+"------ No body shared applications with you --------\n"+WHITE);
                    }
                }
                
                else if(option==5){
                    System.out.println("\n");
                    zsVault.addAudit("Viewed Trash",loginId);
                    if(!zsVault.customerList.get(customerIndex).trash.isTrashEmpty()){
                    int subOption=0;
                    while(subOption!=4){
                    System.out.print("1.View All Deleted Account\n2.Restore \n3.Delete Permanently\n4.Exit\nEnter the option : ");
                    subOption=sc.nextInt();
                    System.out.println("\n");
                    if(subOption==1 ){
                        zsVault.customerList.get(customerIndex).trash.viewAllAccount();
                        System.out.println(BLUE+"-------------- END --------------\n"+WHITE);
                        zsVault.addAudit("Viewed all trash Account",loginId);
                    }
                    else if(subOption==2){
                            System.out.print("Enter the index of account you want to restore : ");
                            int choice=(sc.nextInt()-1);
                            if(choice>-1 && choice<zsVault.customerList.get(customerIndex).trash.trashList.size()){
                                zsVault.customerList.get(customerIndex).restore(choice);
                                System.out.println(GREEN+"--------Restored Successfully --------------\n"+WHITE);
                                if(zsVault.customerList.get(customerIndex).trash.trashList.size()==0){
                                subOption=4;
                            }
                            }
                            else{
                                System.out.println(RED+"///////////// Invalid index ///////////////////\n"+WHITE);
                            }
                        }
                    else if(subOption==3){
                            System.out.print("Enter the index of account you want to delete permanenently : ");
                            int choice=(sc.nextInt()-1);
                            if(choice>-1 && choice<zsVault.customerList.get(customerIndex).trash.trashList.size()){
                            zsVault.customerList.get(customerIndex).trash.deletePermanently(choice);
                            System.out.println(GREEN+"-------- Deleted Successfully --------------\n"+WHITE);
                            zsVault.addAudit("Permanently deleted application ",loginId);
                            if(zsVault.customerList.get(customerIndex).trash.trashList.size()==0){
                                subOption=4;
                            }
                            }
                            else{
                                System.out.println(RED+"////////////////// Invalid index  /////////////////\n"+WHITE);
                            }
                    }
                    else if(subOption!=4){
                        System.out.println(RED+"------------Invalid Option-------------\n"+WHITE);
                    }
                    }
                    }
                    else{
                        System.out.println(CYAN+"--------------Trash is empty------------\n"+WHITE);
                    }
                    zsVault.addAudit("Closed Trash ",loginId);
                }
                else if(option==6){
                    int attempt=0;
                    System.out.println("\n");
                    while(attempt<3){
                    System.out.print("Enter your vault password : ");
                    String checkPassword=sc.nextLine();
                    if(checkPassword.equals(zsVault.customerList.get(customerIndex).password)){
                        System.out.println("You want to edit \n1.Name \t2.Master Password\nEnter Your choice");
                        int choice=sc.nextInt();
                        sc.nextLine();
                        if(choice==1){
                            System.out.print("Enter the new Name : ");
                            String name=sc.nextLine();
                            zsVault.customerList.get(customerIndex).updateName(name);
                            zsVault.userList.get(zsVault.customerList.get(customerIndex).id).updateName(name);
                            System.out.println(GREEN+"----Updated Successfully----\n"+WHITE);
                            zsVault.addAudit("Updated Customer Name ",loginId);
                        }
                        else if(choice==2){
                            System.out.println("Enter the new Password : ");
                            String newPassword=sc.nextLine();
                            zsVault.customerList.get(customerIndex).updatePassword(newPassword);
                            zsVault.userList.get(zsVault.customerList.get(customerIndex).id).updatePassword(newPassword);
                            System.out.println(GREEN+"----Updated Successfully----\n"+WHITE);
                            zsVault.addAudit("Updated vault password ",loginId);
                        }
                        else{
                            System.out.println(RED+"----Invalid Choice ----\n"+WHITE);
                        }
                        break;
                    }
                    else{
                        System.out.println(RED+"------ Wrong password try again -------"+WHITE);
                    }
                    }
                    if(attempt>3){
                        System.out.println(RED+"\n++++++++++++++++++++ MAX ATTEMPT REACHED ++++++++++++++++++\n");
                        System.out.println("\n-------------------- YOU ARE LOGGED OUT --------------------\n"+WHITE);
                        option=7;
                    }
                }
                else if(option!=7){
                    System.out.println(BLUE+"-------Invalid Option-------\n"+WHITE);
                }
                System.out.println("-----------------------------------\n");
            }
        }
         System.out.println(MAGNETA+"---------- Logged Out Successfully --------------");
        zsVault.addAudit("logged Out ",loginId);
        zsVault.end();
    }
    System.out.println("\nThank You Visit Again !!"+WHITE);
    }
    catch(InputMismatchException e){
        System.out.println("Input type mismatched Please try again");
    }
    catch(Exception e){
        System.out.println(e.getMessage());
    }
 }
}