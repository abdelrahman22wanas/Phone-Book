//Name : Marwan Mohammed Mostafa Mahmoud
//ID: 23101901

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
      // Array list used to store all the contacts
    static ArrayList<String[]> contacts = new ArrayList<>();

    public static void main(String[] args) {
        Scanner pb = new Scanner(System.in);

        System.out.println("\t\tWelcome to your Phone Book ");
        int choice;
        do {
            System.out.println(" PLease choose the the number of what you wish to do  ");
            System.out.println(" 1. Add a new contact \n 2. View a contact's info \n 3. Search for a contact \n 4. Edit a contact's info \n 5. Delete a contact \n 6. Exit ");
            System.out.print("\n\t\tYour choice : ");
            choice = pb.nextInt();

            switch (choice) {

                case 1: {addContact();}
                  break;

                case 2: {viewContact();}
                  break;

                case 3: searchContact();{}
                  break;

                case 4: {editContact();}
                  break;

                case 5: {deleteContact();}
                  break;

                case 6: {
                    System.out.println("Thank you for using our services :)");
                    System.exit(0);
                }

                default: {
                    System.out.println("Invalid choice!");
                }
            }
        } while (choice != 6);


    }




    public static void addContact(){
        Scanner pb = new Scanner(System.in);
        System.out.println("PLease enter the following : ");
        System.out.print("\tName :");
        String name = pb.nextLine();
        System.out.print("\tPhone Number :");
        String number = pb.nextLine();
        System.out.print("\tEmail address :");
        String email = pb.nextLine();
        System.out.print("\tAddress (optional):");
        String address = pb.nextLine();

        if (name.isEmpty() || number.isEmpty()) {
            System.out.println("Name and phone number are required!");
        }

        String[] contact = new String[]{name,number,email,address};
         contacts.add(contact);

        System.out.println("Contact added successfully!");

    }

    public static void viewContact(){

         if (contacts.isEmpty()) {
             System.out.println("There are no contacts in your phone book! \n PLease add a new contact! ");
         }

        System.out.println("Your Contacts:");

         //A "For" loop to go through the Array list

        for (int i = 0; i < contacts.size(); i++) {
            String[] contact = contacts.get(i);
            System.out.println((i + 1) + ". Name: " + contact[0] + ", Phone: " + contact[1]
                    + ", Email: " +  contact[2] + ", Address: " + (contact[3].isEmpty() ? "N/A" : contact[3]));
        }
    }


    public static void searchContact(){
        Scanner pb = new Scanner(System.in);

        System.out.println("Enter the name or the phone number of the contact you wish to search for : ");
            String search = pb.nextLine();
            boolean found = false;
        for (String[] contact : contacts) {
            if (contact[0].equalsIgnoreCase(search) || contact[1].equals(search)) {
                System.out.println("Contact Found: Name: " + contact[0]
                        + ", Phone: " + contact[1] + ", Email: " +  contact[2]
                        + ", Address: " + (contact[3].isEmpty() ? "N/A" : contact[3]));

                found = true;
            }
        }

        if (!found) {
            System.out.println("No contact found with the given information.");
        }
    }



    public static void editContact(){
        Scanner pb = new Scanner(System.in);

        viewContact();
        if (contacts.isEmpty()) return;

        System.out.print("Enter the number of the contact you want to edit: ");
        int index = pb.nextInt() - 1;

        if (index < 0 || index >= contacts.size()) {
            System.out.println("Invalid contact number.");
            return;
        }

        String[] contact = contacts.get(index);
        System.out.println("Editing Contact: Name - " + contact[0]);

        System.out.print("New Name (leave empty for no change): ");
        String name = pb.nextLine();
        if (!name.isEmpty()) contact[0] = name;

        System.out.print("New Phone Number (leave empty for no change): ");
        String phoneNumber = pb.nextLine();
        if (!phoneNumber.isEmpty()) contact[1] = phoneNumber;

        System.out.print("New Email Address (leave empty for no change): ");
        String email = pb.nextLine();
        if (!email.isEmpty()) contact[2] = email;

        System.out.print("New Address (leave empty for no change): ");
        String address = pb.nextLine();
        if (!address.isEmpty()) contact[3] = address;

        System.out.println("Contact updated successfully!");
    }








    public static void deleteContact(){
        Scanner pb = new Scanner(System.in);

        //Checker for the list
        if (contacts.isEmpty()) {
            System.out.println("There are no contacts to delete!");
        }


        System.out.println("Enter the name or the phone number of the contact you wish to delete:");
           String search = pb.nextLine();

           boolean deleted = contacts.removeIf(contact -> contact[0].equalsIgnoreCase(search) || contact[1].equals(search));

        if (deleted) {
            System.out.println("Contact deleted successfully!");
        } else {
            System.out.println("No contact found with the given information.");
        }
    }


    //Another way for the "delete" methode using No and The view methode

    /*viewContacts();
        if (contacts.isEmpty()) return;

        System.out.print("Enter the number of the contact you want to delete: ");
    int index = scanner.nextInt() - 1;

        if (index < 0 || index >= contacts.size()) {
        System.out.println("Invalid contact number.");
        return;
    }

        contacts.remove(index);
        System.out.println("Contact deleted successfully!");
}*/















}



