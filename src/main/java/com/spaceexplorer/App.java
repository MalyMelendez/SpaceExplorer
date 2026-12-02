
package com.spaceexplorer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;
import java.io.File;
import org.json.JSONObject;

public class App {

    public static void main(String[] args) throws Exception {

        Scanner input = new Scanner(System.in);

        System.out.println("Welcome to Space Explorer!");

        int option = 0;

        while (option != 3) {

            System.out.println("\nMAIN MENU");
            System.out.println("1. Search for an astronomy picture");
            System.out.println("2. View my collection");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            option = input.nextInt();
            input.nextLine();

            if (option == 1) {

                
System.out.print("Enter a date (YYYY-MM-DD): ");
String date = input.nextLine();

if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
    System.out.println("Invalid date format. Please use YYYY-MM-DD.");
    continue;
}

String response = getAstronomyData(date);


                if (!response.startsWith("Error:")) {
                    displayPicture(response, input);
                } else {
                    System.out.println(response);
                }

           } else if (option == 2) {

                viewCollection();

            } else if (option == 3) {

                System.out.println("Thank you for exploring space!");

            } else {

                System.out.println("Invalid option. Try again.");
            }
        }

        input.close();
    }

    public static String getAstronomyData(String date) throws Exception {

        String formattedDate = date.substring(2).replace("-", "");

        String url = "https://science.nasa.gov/wp-json/wp/v2/apod-basic/"
                + formattedDate;

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() == 200) {
            return response.body();
        } else {
            return "Error: " + response.statusCode();
        }
    }

    public static void displayPicture(String response, Scanner input)
            throws IOException {

        JSONObject astronomyData = new JSONObject(response);

        String title = astronomyData.getString("title");
        String imageDate = astronomyData.getString("date");

        String explanation = cleanExplanation(
                astronomyData.getString("explanation"))
                .replaceFirst("^Explanation:\\s*", "");

        String imageURL = astronomyData.getString("hdurl");

        System.out.println("\nSPACE EXPLORER");
        System.out.println("-------------------------");
        System.out.println("Title: " + title);
        System.out.println("Date: " + imageDate);
        System.out.println("Explanation: " + explanation);
        System.out.println("Image URL: " + imageURL);

        System.out.print("\nWould you like to save this picture? (yes/no): ");
        String answer = input.nextLine();

        if (answer.equalsIgnoreCase("yes")) {
            saveFavorite(title, imageDate, imageURL);
        }
    }

    public static String cleanExplanation(String explanation) {

        return explanation.replaceAll("<[^>]*>", "")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
    }

    public static void saveFavorite(String title, String date, String imageURL)
            throws IOException {

        FileWriter writer = new FileWriter("favorites.txt", true);

        writer.write(title + " | " + date + " | " + imageURL + "\n");

        writer.close();

        System.out.println("Picture saved to your collection!");
    }

public static void viewCollection() throws IOException {

    File file = new File("favorites.txt");

    if (!file.exists() || file.length() == 0) {
        System.out.println("\nYour collection is empty.");
        return;
    }

    Scanner reader = new Scanner(file);

    System.out.println("\nMY SPACE COLLECTION");
    System.out.println("-------------------------");

    while (reader.hasNextLine()) {
        String favorite = reader.nextLine();
        System.out.println(favorite);
    }

    reader.close();
}

}
