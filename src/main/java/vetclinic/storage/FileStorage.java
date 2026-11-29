package vetclinic.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import vetclinic.service.Clinic;

public class FileStorage {
    private final File file;

    public FileStorage(String fileName) {
        this.file = new File(fileName);
    }

    public boolean exists() {
        return file.exists();
    }

    public void save(Clinic clinic) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(clinic);
        }
    }

    public Clinic load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (Clinic) in.readObject();
        }
    }
}
