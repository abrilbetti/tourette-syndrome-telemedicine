package org.tourette.server;

import org.tourette.server.db.Database;
import org.tourette.server.db.DoctorDataAccessObject;
import org.tourette.server.db.PatientDataAccessObject;
import org.tourette.server.db.UserDataAccessObject;
import org.tourette.server.security.AuthenticationService;
import org.tourette.server.service.DoctorService;
import org.tourette.server.service.PatientService;

/**
 * All the services of the server in one object, shared by every client thread.
 * <p>
 * Without it, each new service (symptoms, recordings...) would add one more parameter to the
 * constructors of TelemedicineServer and ClientHandler. With it, adding a service only changes this record.
 * The services keep no per-client state, so all the threads can use the same objects.
 */
public record ServerServices(AuthenticationService authentication, PatientService patients, DoctorService doctors) {

    /** Builds every layer on top of the database: Database -> DAOs -> services. */
    public static ServerServices create(Database database) {
        UserDataAccessObject userDao = new UserDataAccessObject(database);
        PatientDataAccessObject patientDao = new PatientDataAccessObject(database);
        DoctorDataAccessObject doctorDao = new DoctorDataAccessObject(database);
        return new ServerServices(
                new AuthenticationService(userDao),
                new PatientService(patientDao, doctorDao),
                new DoctorService(doctorDao));
    }
}