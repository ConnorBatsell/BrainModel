package buildabrain;

import java.util.Scanner;

/**
 * Simple console UI to interact with your "Build-a-Brain" memory model.
 * This matches your project description: the user can input information,
 * then later prompt the brain to see if it was actually remembered.
 */
public class BrainSimulation {

    public static void main(String[] args) {
        Brain brain = new Brain();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Build-a-Brain: Memory Simulation");
        System.out.println("Author: Connor Batsell");
        System.out.println("Topics: Mind & Brain + Memory");
        System.out.println();

        while (true) {
            System.out.println("Choose an option:");
            System.out.println("1) Encode new memory");
            System.out.println("2) Prompt brain (recall)");
            System.out.println("3) Let time pass (simulate forgetting)");
            System.out.println("4) Quit");
            System.out.print("> ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                System.out.print("Enter what you want the brain to remember: ");
                String content = scanner.nextLine();

                System.out.print("Enter a cue or keyword for this memory (e.g., 'phone number'): ");
                String cue = scanner.nextLine();

                System.out.println("Choose modality:");
                System.out.println("  v = verbal (phonological loop)");
                System.out.println("  s = visual (visuospatial sketchpad)");
                System.out.println("  e = episodic (episodic buffer)");
                System.out.print("> ");
                String m = scanner.nextLine().trim().toLowerCase();

                MemoryModality modality;
                switch (m) {
                    case "v" -> modality = MemoryModality.VERBAL;
                    case "s" -> modality = MemoryModality.VISUAL;
                    case "e" -> modality = MemoryModality.EPISODIC;
                    default -> {
                        System.out.println("Unknown modality; defaulting to VERBAL.");
                        modality = MemoryModality.VERBAL;
                    }
                }

                brain.encodeExperience(content, cue, modality);
                System.out.println("Memory encoded into working memory.\n");

            } else if (choice.equals("2")) {
                System.out.print("Enter your prompt (cue) to see if the brain remembers: ");
                String prompt = scanner.nextLine();
                MemorySearchResult result = brain.promptBrain(prompt);
                System.out.println(result + "\n");

            } else if (choice.equals("3")) {
                System.out.print("How many time steps should pass (e.g., 1–10)? ");
                try {
                    int ticks = Integer.parseInt(scanner.nextLine().trim());
                    brain.passTime(ticks);
                    System.out.println("Time passed: " + ticks + " ticks. Some memories may have decayed.\n");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number.\n");
                }

            } else if (choice.equals("4")) {
                System.out.println("Exiting simulation. Goodbye!");
                break;
            } else {
                System.out.println("Unknown choice.\n");
            }
        }

        scanner.close();
    }
}
