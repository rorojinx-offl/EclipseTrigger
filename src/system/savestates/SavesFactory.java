package system.savestates;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** This class is responsible for writing and reading of game states to and from the local filesystem.*/
public class SavesFactory {
    /** Saves the provided game state to the local filesystem.<br>
     * <br>
     * This method serializes the provided {@link SaveData} object and writes it to a file in the "saves" directory. The
     * file is created within this directory and has a .sav extension. Should the file/directory not exist then it will
     * attempt to create them for you. If there is an existing file with the same filename it will overwrite the contents
     * of the files.
     * @param data The {@link SaveData} object representing the game state to be saved.
     * @param fileName A string indicating the name of the file without the extension.
     * @throws NullPointerException if the save data or filename is null.
     * @see SaveData*/
    public void saveGame(SaveData data, String fileName){
        //Try-catch with resources to ensure the OutputStream is closed after completion or handling of exception
        try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("saves/"+fileName+".sav"))){
            //Write the game state to the file in serialized form
            out.writeObject(data);
        }
        catch (Exception e){
            //Throw an error to the user should the save process not work properly.
            System.err.println("Error saving game: "+e.getMessage());
        }
    }

    /** Loads a saved game state from the local file system. <br>
     * <br>
     * This method reads a serialized {@link SaveData} object from a file in the "saves" directory. The file should have
     * the .sav extension. If an error occurs while reading the file (file doesn't exist or data couldn't be deserialized),
     * the method will also log the error and return null.
     * @param fileName The name of the file without the extension to load the saved game from.
     * @return The {@link SaveData} object representing the loaded game state, or null if the loading fails.
     * @throws NullPointerException if the file name is null.
     * @see SaveData*/
    public SaveData loadGame(String fileName){
        //Try-catch with resources to ensure the InputStream is closed after completion or handling of exception
        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream("saves/"+fileName+".sav"))){
            //Read the game state from the file and the object being read must be cast to the SaveData type
            return (SaveData) in.readObject();
        }
        catch (Exception e){
            //Throw an error to the user and return null should the load process not work properly.
            System.err.println("Error loading game: "+e.getMessage());
            return null;
        }
    }
}
