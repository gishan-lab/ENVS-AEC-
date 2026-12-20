package com.example

import com.example.data.local.*
import com.example.data.model.AppLanguage
import com.example.data.model.UserRole
import com.example.data.repository.ScholarRepository
import com.example.domain.AcademicScopeHelper
import com.example.security.SecurityUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AllCollegeRegistrationTest {

    private fun createInMemoryDb(): ScholarDatabase {
        val ctx = RuntimeEnvironment.getApplication()
        return androidx.room.Room.inMemoryDatabaseBuilder(ctx, ScholarDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @Test
    fun seedsAllUgPgCoursesAndCascadesStateUniversityCollege() {
        val courses = IndiaInstitutionSeedData.defaultCourses()
        val codes = courses.map { it.code }.toSet()
        assertTrue(codes.containsAll(setOf("BA", "BSc", "BCom", "BCA", "BSW", "MA", "MSc", "MCom")))

        val univs = IndiaInstitutionSeedData.defaultUniversities()
        val wbUnivs = AcademicScopeHelper.universitiesForState(univs, "state_wb")
        val dlUnivs = AcademicScopeHelper.universitiesForState(univs, "state_dl")
        assertTrue(wbUnivs.any { it.id == "univ_cu_ba" })
        assertFalse(wbUnivs.any { it.id == "univ_du_ba" })
        assertTrue(dlUnivs.any { it.id == "univ_du_ba" })

        val colleges = IndiaInstitutionSeedData.defaultColleges()
        val cuColleges = AcademicScopeHelper.collegesForUniversity(colleges, "univ_cu_ba", "state_wb")
        assertTrue(cuColleges.any { it.id == "col_bankim_sardar" })
        assertFalse(cuColleges.any { it.id == "col_hindu_du" })
    }

    @Test
    fun contentSeparationPreventsMixingDifferentUniversities() {
        assertTrue(AcademicScopeHelper.matchesInstitutionScope("ALL", "ALL", "univ_du_ba", "col_hindu_du"))
        assertTrue(AcademicScopeHelper.matchesInstitutionScope("univ_cu_ba", "ALL", "univ_cu_ba", "col_asutosh"))
        assertFalse(AcademicScopeHelper.matchesInstitutionScope("univ_cu_ba", "ALL", "univ_du_ba", "col_hindu_du"))
        assertTrue(AcademicScopeHelper.matchesInstitutionScope("univ_cu_ba", "col_bankim_sardar", "univ_cu_ba", "col_bankim_sardar"))
        assertFalse(AcademicScopeHelper.matchesInstitutionScope("univ_cu_ba", "col_bankim_sardar", "univ_cu_ba", "col_asutosh"))
    }

    @Test
    fun openRegistrationHashesPasswordPreventsDuplicatesAndTracksPendingSuggestion() = runBlocking {
        val db = createInMemoryDb()
        try {
            val dao = db.scholarDao()
            IndiaInstitutionSeedData.seedIfMissing(dao)
            val prefs = PreferencesManager(RuntimeEnvironment.getApplication())
            val repo = ScholarRepository(dao, prefs)

            // 1. Register student from another college with a missing college suggestion
            val regRes = repo.registerOpenStudent(
                fullName = "Ananya Sen",
                email = "ananya.sen@example.edu",
                phone = null,
                password = "StrongPassword123",
                stateId = "state_mh",
                universityId = "univ_mu",
                collegeId = "",
                courseId = "course_bca",
                academicSessionId = "sess_2026_27",
                semesterId = "sem_mu_1",
                selectedSubjectIds = listOf("sub_bca_1"),
                subjectSummaryName = "BCA-101",
                language = AppLanguage.ENGLISH,
                customUniversityName = "",
                customCollegeName = "New Horizon Science College",
                customCity = "Thane",
                stateName = "Maharashtra",
                parentUniversityName = "University of Mumbai"
            )
            assertTrue(regRes.isSuccess)
            val user = regRes.getOrThrow()
            assertEquals("PENDING_VERIFICATION", user.institutionStatus)
            assertTrue(SecurityUtils.verifySecret("StrongPassword123", user.passwordSalt, user.passwordHash))

            // 2. Duplicate email must fail
            val dupRes = repo.registerOpenStudent(
                fullName = "Duplicate User",
                email = "ANANYA.SEN@example.edu",
                phone = null,
                password = "AnotherPassword123",
                stateId = "state_mh",
                universityId = "univ_mu",
                collegeId = "col_xaviers_mum",
                courseId = "course_bca",
                academicSessionId = "sess_2026_27",
                semesterId = "sem_mu_1",
                selectedSubjectIds = emptyList(),
                subjectSummaryName = "",
                language = AppLanguage.ENGLISH
            )
            assertTrue(dupRes.isFailure)

            // 3. Pending suggestion must exist with explicit PENDING_VERIFICATION status
            val suggestions = dao.observeInstitutionSuggestions().first()
            assertEquals(1, suggestions.size)
            assertEquals("PENDING_VERIFICATION", suggestions.first().status)
            assertEquals("New Horizon Science College", suggestions.first().institutionName)

            // 4. Super Admin approves -> adds official college & updates student to VERIFIED
            val admin = UserEntity(
                id = "admin_1",
                fullName = "Super Admin",
                email = "admin@envs.edu",
                phone = null,
                role = UserRole.SUPER_ADMIN.name,
                courseId = "course_ba",
                universityId = "univ_cu_ba",
                semesterId = "sem_cu_ba_1",
                preferredLanguage = "en"
            )
            val reviewRes = repo.reviewInstitutionSuggestion(
                admin = admin,
                suggestionId = suggestions.first().id,
                approve = true,
                correctedName = "New Horizon Science College, Thane",
                adminNote = "Verified UGC recognition"
            )
            assertTrue(reviewRes.isSuccess)

            val updatedStudent = dao.getUserById(user.id)!!
            assertEquals("VERIFIED", updatedStudent.institutionStatus)
            val allColleges = dao.observeColleges().first()
            assertTrue(allColleges.any { it.name == "New Horizon Science College, Thane" && it.isVerified })
        } finally {
            db.close()
        }
    }
}
