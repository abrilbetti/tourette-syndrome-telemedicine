package org.tourette.server.service;

import org.tourette.common.exceptions.NotFoundException;
import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.Doctor;
import org.tourette.server.db.DoctorDataAccessObject;

/**
 * Rules of what a logged-in doctor does. For now only the doctor's own profile;
 * the list of patients, their reports and the doctor's notes will be added here.
 */
public class DoctorService {

    private final DoctorDataAccessObject doctorDao;

    public DoctorService(DoctorDataAccessObject doctorDao) {
        this.doctorDao = doctorDao;
    }

    /**
     * @throws NotFoundException if the doctor does not exist
     * @throws StorageException  if the database fails
     */
    public Doctor getProfile(int doctorId) throws NotFoundException, StorageException {
        return doctorDao.findById(doctorId).orElseThrow(() -> new NotFoundException("Doctor", doctorId));
    }
}
