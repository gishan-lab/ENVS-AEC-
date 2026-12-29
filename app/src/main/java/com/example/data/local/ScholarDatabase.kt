package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        CourseEntity::class,
        UniversityEntity::class,
        SemesterEntity::class,
        SubjectEntity::class,
        ChapterEntity::class,
        StudyMaterialEntity::class,
        QuestionEntity::class,
        StudentUploadEntity::class,
        BookmarkEntity::class,
        ChapterCompletionEntity::class,
        ReadingProgressEntity::class,
        HistoryEventEntity::class,
        MockTestEntity::class,
        MockTestAttemptEntity::class,
        NotificationEntity::class,
        SystemLogEntity::class,
        BrandingSettingsEntity::class,
        CreatorProfileEntity::class,
        PreviousYearPaperEntity::class,
        CollegeNoticeEntity::class,
        StudentAchievementEntity::class,
        StudentCertificateEntity::class,
        ExamSessionEntity::class,
        CertificateSettingsEntity::class,
        OtpChallengeEntity::class,
        ProfileChangeRequestEntity::class,
        ProfileChangeLogEntity::class,
        UnassignedPdfEntity::class,
        RegistrationNotificationEntity::class,
        StateEntity::class,
        CollegeEntity::class,
        AcademicSessionEntity::class,
        InstitutionSuggestionEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class ScholarDatabase : RoomDatabase() {
    abstract fun scholarDao(): ScholarDao

    companion object {
        @Volatile
        private var INSTANCE: ScholarDatabase? = null

        fun getInstance(context: Context): ScholarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `branding_settings` (
                        `id` TEXT NOT NULL,
                        `activeLogoPath` TEXT,
                        `previousLogoPath` TEXT,
                        `bannerImagePath` TEXT,
                        `showOnSplash` INTEGER NOT NULL,
                        `showOnAuth` INTEGER NOT NULL,
                        `showOnHomeHeader` INTEGER NOT NULL,
                        `showOnTopBar` INTEGER NOT NULL,
                        `showOnAbout` INTEGER NOT NULL,
                        `showOnProfile` INTEGER NOT NULL,
                        `showOnLoading` INTEGER NOT NULL,
                        `updatedByAdminId` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `users` ADD COLUMN `avatarPath` TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `creator_profiles` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `roleTitle` TEXT NOT NULL,
                        `quote` TEXT NOT NULL,
                        `aboutText` TEXT NOT NULL,
                        `missionTitle` TEXT NOT NULL,
                        `missionSubtitle` TEXT NOT NULL,
                        `instructionsText` TEXT NOT NULL,
                        `contactEmail` TEXT NOT NULL,
                        `contactPhone` TEXT NOT NULL,
                        `avatarPath` TEXT,
                        `updatedByAdminId` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `previous_year_papers` (
                        `id` TEXT NOT NULL,
                        `courseId` TEXT NOT NULL,
                        `semesterId` TEXT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `examType` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `durationLabel` TEXT NOT NULL,
                        `totalMarks` INTEGER NOT NULL,
                        `questionPaperText` TEXT NOT NULL,
                        `answerKeyText` TEXT NOT NULL,
                        `importantQuestionsJson` TEXT NOT NULL,
                        `pdfPath` TEXT,
                        `pdfFileName` TEXT,
                        `createdByUserId` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `college_notices` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `body` TEXT NOT NULL,
                        `courseId` TEXT NOT NULL,
                        `semesterId` TEXT NOT NULL,
                        `pdfPath` TEXT,
                        `pdfFileName` TEXT,
                        `isPinned` INTEGER NOT NULL,
                        `publishedBy` TEXT NOT NULL,
                        `publishedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `student_achievements` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `badgeKey` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `xpPoints` INTEGER NOT NULL,
                        `unlockedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `student_certificates` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `studentName` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `referenceId` TEXT NOT NULL,
                        `scoreSummary` TEXT NOT NULL,
                        `xpEarned` INTEGER NOT NULL,
                        `issuedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `mock_test_attempts` ADD COLUMN `isVerified` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `mock_test_attempts` ADD COLUMN `adminCorrectionNote` TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `courseName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `universityName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `semesterTitle` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `subjectName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `examTitle` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `marksObtained` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `totalMarks` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `percentage` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `rank` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `status` TEXT NOT NULL DEFAULT 'VALID'")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `revokedReason` TEXT")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `revokedByAdminId` TEXT")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `revokedAt` INTEGER")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `reissuedFromCertId` TEXT")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `pdfPath` TEXT")
                db.execSQL("ALTER TABLE `student_certificates` ADD COLUMN `verificationUrl` TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exam_sessions` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `testId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `submittedAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `certificate_settings` (
                        `id` TEXT NOT NULL,
                        `minPassPercentage` INTEGER NOT NULL,
                        `designTheme` TEXT NOT NULL,
                        `customSignaturePath` TEXT,
                        `signatureLabel` TEXT NOT NULL,
                        `signatoryOrg` TEXT NOT NULL,
                        `updatedByAdminId` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `users` ADD COLUMN `studentId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `dateOfBirth` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `isPhoneVerified` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `dobPrivate` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `registrationDate` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `lastLoginDate` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `accountStatus` TEXT NOT NULL DEFAULT 'ACTIVE'")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `activeSessionHash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `sessionExpiresAt` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `otp_challenges` (
                        `id` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `purpose` TEXT NOT NULL,
                        `otpHash` TEXT NOT NULL,
                        `otpSalt` TEXT NOT NULL,
                        `attemptsRemaining` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `expiresAt` INTEGER NOT NULL,
                        `consumedAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `users` ADD COLUMN `subjectName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `subjectCode` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `profile_change_requests` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `studentName` TEXT NOT NULL,
                        `currentStudentId` TEXT NOT NULL,
                        `requestedStudentId` TEXT NOT NULL,
                        `currentSubjectName` TEXT NOT NULL,
                        `requestedSubjectName` TEXT NOT NULL,
                        `currentSubjectCode` TEXT NOT NULL,
                        `requestedSubjectCode` TEXT NOT NULL,
                        `currentCourseId` TEXT NOT NULL,
                        `requestedCourseId` TEXT NOT NULL,
                        `currentUniversityId` TEXT NOT NULL,
                        `requestedUniversityId` TEXT NOT NULL,
                        `currentSemesterId` TEXT NOT NULL,
                        `requestedSemesterId` TEXT NOT NULL,
                        `reason` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `adminNote` TEXT NOT NULL,
                        `reviewedByAdminId` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `reviewedAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `profile_change_logs` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `actorId` TEXT NOT NULL,
                        `changedField` TEXT NOT NULL,
                        `oldValue` TEXT NOT NULL,
                        `newValue` TEXT NOT NULL,
                        `verificationType` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `unassigned_pdfs` (
                        `id` TEXT NOT NULL,
                        `fileName` TEXT NOT NULL,
                        `displayTitle` TEXT NOT NULL,
                        `localPath` TEXT NOT NULL,
                        `pageCount` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `assignedCourseId` TEXT NOT NULL,
                        `assignedSemesterId` TEXT NOT NULL,
                        `assignedSubjectId` TEXT NOT NULL,
                        `assignedChapterId` TEXT NOT NULL,
                        `uploadedByUserId` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `registration_notifications` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `studentName` TEXT NOT NULL,
                        `studentId` TEXT NOT NULL,
                        `mobileNumber` TEXT NOT NULL,
                        `courseName` TEXT NOT NULL,
                        `semesterTitle` TEXT NOT NULL,
                        `recipientEmail` TEXT NOT NULL,
                        `emailStatus` TEXT NOT NULL,
                        `statusMessage` TEXT NOT NULL,
                        `attemptCount` INTEGER NOT NULL,
                        `registeredAt` INTEGER NOT NULL,
                        `lastAttemptAt` INTEGER,
                        `sentAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `users` ADD COLUMN `stateId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `collegeId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `academicSessionId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `selectedSubjectIdsJson` TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `institutionStatus` TEXT NOT NULL DEFAULT 'VERIFIED'")
                db.execSQL("ALTER TABLE `users` ADD COLUMN `customInstitutionNote` TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE `courses` ADD COLUMN `level` TEXT NOT NULL DEFAULT 'UG'")

                db.execSQL("ALTER TABLE `universities` ADD COLUMN `stateId` TEXT NOT NULL DEFAULT 'state_wb'")
                db.execSQL("ALTER TABLE `universities` ADD COLUMN `isVerified` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `universities` ADD COLUMN `supportedCourseIdsCsv` TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE `study_materials` ADD COLUMN `universityId` TEXT NOT NULL DEFAULT 'ALL'")
                db.execSQL("ALTER TABLE `study_materials` ADD COLUMN `collegeId` TEXT NOT NULL DEFAULT 'ALL'")

                db.execSQL("ALTER TABLE `mock_tests` ADD COLUMN `universityId` TEXT NOT NULL DEFAULT 'ALL'")
                db.execSQL("ALTER TABLE `mock_tests` ADD COLUMN `collegeId` TEXT NOT NULL DEFAULT 'ALL'")

                db.execSQL("ALTER TABLE `previous_year_papers` ADD COLUMN `universityId` TEXT NOT NULL DEFAULT 'ALL'")
                db.execSQL("ALTER TABLE `previous_year_papers` ADD COLUMN `collegeId` TEXT NOT NULL DEFAULT 'ALL'")

                db.execSQL("ALTER TABLE `college_notices` ADD COLUMN `universityId` TEXT NOT NULL DEFAULT 'ALL'")
                db.execSQL("ALTER TABLE `college_notices` ADD COLUMN `collegeId` TEXT NOT NULL DEFAULT 'ALL'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `states` (
                        `id` TEXT NOT NULL,
                        `code` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `colleges` (
                        `id` TEXT NOT NULL,
                        `universityId` TEXT NOT NULL,
                        `stateId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `shortCode` TEXT NOT NULL,
                        `city` TEXT NOT NULL,
                        `supportedCourseIdsCsv` TEXT NOT NULL,
                        `isVerified` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `academic_sessions` (
                        `id` TEXT NOT NULL,
                        `label` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `institution_suggestions` (
                        `id` TEXT NOT NULL,
                        `suggestedByUserId` TEXT NOT NULL,
                        `suggestedByName` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `stateId` TEXT NOT NULL,
                        `stateName` TEXT NOT NULL,
                        `parentUniversityId` TEXT NOT NULL,
                        `parentUniversityName` TEXT NOT NULL,
                        `institutionName` TEXT NOT NULL,
                        `shortCode` TEXT NOT NULL,
                        `city` TEXT NOT NULL,
                        `courseIdsCsv` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `adminNote` TEXT NOT NULL,
                        `correctedName` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `reviewedAt` INTEGER,
                        `reviewedByAdminId` TEXT,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private fun buildDatabase(context: Context): ScholarDatabase {
            lateinit var db: ScholarDatabase
            db = Room.databaseBuilder(
                context.applicationContext,
                ScholarDatabase::class.java,
                "scholarhub_database"
            )
                .addMigrations(
                    MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                    MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9
                )
                .addCallback(object : Callback() {
                    override fun onCreate(supportDb: SupportSQLiteDatabase) {
                        super.onCreate(supportDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedInitialCurriculum(db.scholarDao())
                        }
                    }

                    override fun onOpen(supportDb: SupportSQLiteDatabase) {
                        super.onOpen(supportDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedExtrasIfEmpty(db.scholarDao())
                        }
                    }
                })
                .build()
            return db
        }

        suspend fun seedInitialCurriculum(dao: ScholarDao) {
            val courses = IndiaInstitutionSeedData.defaultCourses()
            dao.insertCourses(courses)

            val universities = IndiaInstitutionSeedData.defaultUniversities()
            dao.insertUniversities(universities)

            val semesters = listOf(
                SemesterEntity("sem_cu_ba_1", "univ_cu_ba", 1, "1st Semester"),
                SemesterEntity("sem_cu_ba_2", "univ_cu_ba", 2, "2nd Semester"),
                SemesterEntity("sem_du_ba_1", "univ_du_ba", 1, "1st Semester"),
                SemesterEntity("sem_ju_bsc_1", "univ_ju_bsc", 1, "1st Semester"),
                SemesterEntity("sem_ju_bsc_2", "univ_ju_bsc", 2, "2nd Semester"),
                SemesterEntity("sem_du_bcom_1", "univ_du_bcom", 1, "1st Semester")
            )
            dao.insertSemesters(semesters)

            val subjects = listOf(
                SubjectEntity("sub_envs_101", "sem_cu_ba_1", "ENVS", "Environmental Studies (ENVS)", "CVAC ENVS01 • Ecosystems, biodiversity, natural resources, pollution control & sustainable development."),
                SubjectEntity("sub_phil_101", "sem_cu_ba_1", "PHIL-101", "Philosophy", "Nature of philosophy, branches of philosophy, Indian and Western philosophical traditions."),
                SubjectEntity("sub_econ_101", "sem_cu_ba_1", "ECON-101", "Introductory Microeconomics", "Consumer theory, demand elasticity, production & market equilibrium."),
                SubjectEntity("sub_pol_102", "sem_cu_ba_1", "POLS-102", "Indian Constitutional Law", "Fundamental rights, directive principles & federal structure."),
                SubjectEntity("sub_beng_201", "sem_cu_ba_2", "BENG-201", "Modern Bengali Literature", "19th and 20th century literary movements and prose."),
                SubjectEntity("sub_hist_101", "sem_du_ba_1", "HIST-101", "Ancient Indian History", "Indus Valley Civilization, Vedic age & Mauryan administration."),
                SubjectEntity("sub_cs_101", "sem_ju_bsc_1", "CS-101", "Data Structures & Algorithms", "Arrays, linked lists, stacks, queues, trees & asymptotic complexity."),
                SubjectEntity("sub_phy_201", "sem_ju_bsc_2", "PHY-201", "Classical Mechanics & Optics", "Newtonian dynamics, wave interference & diffraction."),
                SubjectEntity("sub_acc_101", "sem_du_bcom_1", "COM-101", "Financial Accounting", "Double-entry ledger, trial balance & corporate financial statements.")
            )
            dao.insertSubjects(subjects)

            val chapters = listOf(
                ChapterEntity("ch_envs_1", "sub_envs_101", 1, "Multidisciplinary Nature of ENVS", "Environment components, ecosystems, energy flow and ecological pyramids."),
                ChapterEntity("ch_envs_2", "sub_envs_101", 2, "Biodiversity & Conservation", "Hotspots of India, endangered species, in-situ and ex-situ conservation."),
                ChapterEntity("ch_phil_1", "sub_phil_101", 1, "Nature of Philosophy", "Philosophy as love of wisdom, critical thinking, logical reasoning and search for truth."),
                ChapterEntity("ch_phil_2", "sub_phil_101", 2, "Branches of Philosophy", "Metaphysics, epistemology, ethics, logic and aesthetics."),
                ChapterEntity("ch_econ_1", "sub_econ_101", 1, "Law of Demand & Elasticity", "Demand schedules, price elasticity, income elasticity and consumer surplus."),
                ChapterEntity("ch_econ_2", "sub_econ_101", 2, "Theory of Production & Cost", "Short-run variable proportions, isoquants and economies of scale."),
                ChapterEntity("ch_pol_1", "sub_pol_102", 1, "Fundamental Rights (Articles 12–35)", "Right to Equality, Freedom, Constitutional Remedies and Writ Jurisdiction."),
                ChapterEntity("ch_cs_1", "sub_cs_101", 1, "Asymptotic Analysis & Linked Lists", "Big-O, Theta, Omega notation and singly/doubly linked list operations."),
                ChapterEntity("ch_cs_2", "sub_cs_101", 2, "Stacks, Queues & Binary Trees", "LIFO/FIFO structures, infix-postfix evaluation and tree traversals."),
                ChapterEntity("ch_acc_1", "sub_acc_101", 1, "Accounting Principles & Double Entry", "GAAP conventions, journalizing, ledger posting and trial balance errors."),
                ChapterEntity("ch_beng_1", "sub_beng_201", 1, "রবীন্দ্রনাথ ও আধুনিক বাংলা গদ্য", "ছোটগল্পের উদ্ভব, রবীন্দ্র-সাহিত্যের মানবিক দৃষ্টিভঙ্গি এবং গদ্যরীতি।"),
                ChapterEntity("ch_hist_1", "sub_hist_101", 1, "Indus Valley & Mauryan Polity", "Urban planning of Harappa, Kautilya's Arthashastra and Ashoka's Dhamma.")
            )
            dao.insertChapters(chapters)

            val materials = listOf(
                StudyMaterialEntity(
                    id = "mat_econ_1",
                    chapterId = "ch_econ_1",
                    title = "Demand, Elasticity & Consumer Equilibrium",
                    type = "DETAILED_NOTES",
                    originalLanguage = "en",
                    summary = "Comprehensive exam-ready breakdown of the Law of Demand, determinants of elasticity, and Marshallian vs. Hicksian demand behavior.",
                    sectionsJson = """
                        [
                          {"heading":"1. Law of Demand","subheading":"Inverse Price-Quantity Relationship","body":"Ceteris paribus (all other factors remaining constant), when the price of a normal good rises, its quantity demanded falls, and when price falls, quantity demanded rises. This negative slope reflects both the substitution effect and the income effect."},
                          {"heading":"2. Price Elasticity of Demand (PED)","subheading":"Measuring Responsiveness","body":"PED = (% Change in Quantity Demanded) / (% Change in Price). Goods with close substitutes or luxury status show elastic demand (|PED| > 1), while necessities such as insulin or staple grains exhibit inelastic demand (|PED| < 1)."},
                          {"heading":"3. Exceptions to the Law","subheading":"Giffen & Veblen Goods","body":"Giffen goods are strongly inferior staples whose negative income effect outweighs the substitution effect, producing an upward-sloping demand curve. Veblen goods derive prestige from high prices."}
                        ]
                    """.trimIndent(),
                    definitionsJson = """
                        [
                          {"term":"Price Elasticity of Demand","definition":"Percentage change in quantity demanded divided by percentage change in price."},
                          {"term":"Consumer Surplus","definition":"Difference between the maximum price a consumer is willing to pay and the actual market price paid."},
                          {"term":"Cross Elasticity","definition":"Responsiveness of demand for Good X to a change in the price of related Good Y."}
                        ]
                    """.trimIndent(),
                    comparisonTableJson = """
                        {
                          "headers":["Type","Elasticity Value","Curve Shape","Example"],
                          "rows":[
                            ["Perfectly Elastic","Infinity","Horizontal","Pure competition commodity"],
                            ["Elastic","|Ed| > 1","Flatter slope","Air travel, branded electronics"],
                            ["Unitary Elastic","|Ed| = 1","Rectangular hyperbola","Constant expenditure goods"],
                            ["Inelastic","|Ed| < 1","Steeper slope","Salt, life-saving medicine"]
                          ]
                        }
                    """.trimIndent(),
                    keyPointsJson = """["Ceteris paribus assumption holds income, tastes, and related prices fixed.","Total Revenue rises when price decreases only if demand is elastic.","Cross elasticity is positive for substitutes and negative for complements.","Arc elasticity uses midpoint averages to avoid base-point bias."]""",
                    revisionSummary = "Remember: Slope ≠ Elasticity. A straight-line demand curve has constant slope but varying elasticity—elastic above the midpoint, unitary at the midpoint, and inelastic below.",
                    bnTranslation = "চাহিদার সূত্র: অন্যান্য অবস্থা অপরিবর্তিত থাকলে কোনো দ্রব্যের দাম বাড়লে চাহিদা কমে এবং দাম কমলে চাহিদা বাড়ে। স্থিতিস্থাপকতা হলো দামের পরিবর্তনের সাপেক্ষে চাহিদার পরিমাণের সাড়া দেওয়ার হার।",
                    hiTranslation = "माँग का नियम: अन्य बातें समान रहने पर किसी वस्तु की कीमत बढ़ने पर उसकी माँग कम हो जाती है और कीमत घटने पर माँग बढ़ जाती है। कीमत लोच मूल्य परिवर्तन के प्रति माँग की संवेदनशीलता को मापती है।",
                    approvalStatus = "APPROVED"
                ),
                StudyMaterialEntity(
                    id = "mat_cs_1",
                    chapterId = "ch_cs_1",
                    title = "Big-O Complexity & Linked List Architecture",
                    type = "DETAILED_NOTES",
                    originalLanguage = "en",
                    summary = "Master time/space trade-offs, asymptotic bounds (O, Ω, Θ), and pointer manipulation in singly and doubly linked lists.",
                    sectionsJson = """
                        [
                          {"heading":"1. Asymptotic Bounds","subheading":"Worst, Best, and Tight Bounds","body":"Big-O (O) establishes an upper bound on growth rate as input size n approaches infinity. Omega (Ω) provides a lower bound, while Theta (Θ) describes a tight bound when upper and lower growth orders match."},
                          {"heading":"2. Singly vs. Doubly Linked Lists","subheading":"Memory Layout & Pointers","body":"Unlike contiguous arrays, linked lists allocate nodes dynamically in heap memory. Each node stores data plus a next pointer (and prev pointer in doubly linked lists), enabling O(1) head/tail insertion without shifting elements."}
                        ]
                    """.trimIndent(),
                    definitionsJson = """
                        [
                          {"term":"Time Complexity","definition":"Function describing the number of primitive operations executed relative to input size n."},
                          {"term":"Sentinel (Dummy) Node","definition":"Boundary placeholder node used to simplify edge-case pointer checks during insertion and deletion."}
                        ]
                    """.trimIndent(),
                    comparisonTableJson = """
                        {
                          "headers":["Operation","Dynamic Array","Singly Linked List","Doubly Linked List"],
                          "rows":[
                            ["Random Access (i-th)","O(1)","O(n)","O(n)"],
                            ["Insert at Head","O(n)","O(1)","O(1)"],
                            ["Delete Known Node","O(n)","O(n) without prev","O(1)"]
                          ]
                        }
                    """.trimIndent(),
                    keyPointsJson = """["Drop lower-order terms and constant factors in Big-O.","Arrays offer superior CPU cache locality compared to linked lists.","Floyd's cycle detection finds loops in O(n) time and O(1) space."]""",
                    revisionSummary = "Use arrays when index lookup dominates; use linked lists when frequent O(1) insertions/deletions at known positions dominate.",
                    bnTranslation = "বিগ-ও (Big-O) নোটেশন অ্যালগরিদমের সর্বোচ্চ সময় বা মেমরি বৃদ্ধির হার নির্দেশ করে। লিংকড লিস্টে প্রতিটি নোড ডেটা এবং পরবর্তী নোডের ঠিকানা ধারণ করে।",
                    hiTranslation = "बिग-ओ (Big-O) संकेतन इनपुट आकार बढ़ने पर एल्गोरिदम के समय या मेमोरी की ऊपरी सीमा को दर्शाता है। लिंक्ड लिस्ट में प्रत्येक नोड डेटा और अगले नोड का पॉइंटर रखता है।",
                    approvalStatus = "APPROVED"
                ),
                StudyMaterialEntity(
                    id = "mat_pol_1",
                    chapterId = "ch_pol_1",
                    title = "Fundamental Rights & Constitutional Remedies",
                    type = "SHORT_NOTES",
                    originalLanguage = "en",
                    summary = "Part III of the Indian Constitution (Articles 12–35) guarantees enforceable civil liberties and empowers courts to issue five writs.",
                    sectionsJson = """
                        [
                          {"heading":"1. Six Categories of Fundamental Rights","subheading":"Articles 14 to 32","body":"Includes Right to Equality (14–18), Right to Freedom (19–22), Right against Exploitation (23–24), Right to Freedom of Religion (25–28), Cultural & Educational Rights (29–30), and Constitutional Remedies (32)."},
                          {"heading":"2. Writ Jurisdiction","subheading":"Article 32 & Article 226","body":"Dr. B.R. Ambedkar called Article 32 the 'heart and soul' of the Constitution. The Supreme Court (Art. 32) and High Courts (Art. 226) issue Habeas Corpus, Mandamus, Prohibition, Certiorari, and Quo Warranto."}
                        ]
                    """.trimIndent(),
                    definitionsJson = """
                        [
                          {"term":"Habeas Corpus","definition":"'To have the body' — protects individuals against unlawful detention."},
                          {"term":"Mandamus","definition":"'We command' — directs a public official or body to perform a mandatory legal duty."}
                        ]
                    """.trimIndent(),
                    comparisonTableJson = """
                        {
                          "headers":["Writ","Literal Meaning","Issued Against"],
                          "rows":[
                            ["Habeas Corpus","Produce the body","State or private unlawful detention"],
                            ["Mandamus","We command","Public authorities failing statutory duty"],
                            ["Certiorari","To be certified","Lower courts/tribunals exceeding jurisdiction"]
                          ]
                        }
                    """.trimIndent(),
                    keyPointsJson = """["Article 13 declares laws inconsistent with Fundamental Rights void.","Articles 20 and 21 cannot be suspended even during a National Emergency.","High Court writ power under Art. 226 covers both Fundamental and legal rights."]""",
                    revisionSummary = "Part III = Magna Carta of India. Art. 14 guarantees equality before law; Art. 21 guarantees life and personal liberty; Art. 32 enforces them.",
                    bnTranslation = "ভারতীয় সংবিধানের তৃতীয় অংশে (ধারা ১২–৩৫) মৌলিক অধিকারগুলি বর্ণিত আছে। ৩২ নম্বর ধারাকে সংবিধানের হৃদয় ও আত্মা বলা হয়।",
                    hiTranslation = "भारतीय संविधान के भाग III (अनुच्छेद 12–35) में मौलिक अधिकारों की गारंटी दी गई है। अनुच्छेद 32 को संविधान का हृदय और आत्मा कहा गया है।",
                    approvalStatus = "APPROVED"
                ),
                StudyMaterialEntity(
                    id = "mat_acc_1",
                    chapterId = "ch_acc_1",
                    title = "Double-Entry Bookkeeping & Trial Balance",
                    type = "SHORT_NOTES",
                    originalLanguage = "en",
                    summary = "Core accounting equation (Assets = Liabilities + Equity), golden rules of debit/credit, and error classification.",
                    sectionsJson = """
                        [
                          {"heading":"1. Golden Rules of Accounting","subheading":"Personal, Real & Nominal Accounts","body":"Personal: Debit the receiver, Credit the giver. Real: Debit what comes in, Credit what goes out. Nominal: Debit all expenses and losses, Credit all incomes and gains."}
                        ]
                    """.trimIndent(),
                    definitionsJson = """
                        [
                          {"term":"Accrual Concept","definition":"Revenues and expenses are recognized when earned or incurred, regardless of when cash changes hands."}
                        ]
                    """.trimIndent(),
                    comparisonTableJson = """{"headers":["Account Type","Debit Rule","Credit Rule"],"rows":[["Personal","Receiver","Giver"],["Real","Comes in","Goes out"],["Nominal","Expenses/Losses","Incomes/Gains"]]}""",
                    keyPointsJson = """["Every transaction affects at least two accounts equally.","Compensating errors do not break trial balance equality."]""",
                    revisionSummary = "Check the Golden Rules and verify whether an error is one-sided (uses Suspense A/c) or two-sided.",
                    approvalStatus = "APPROVED"
                ),
                StudyMaterialEntity(
                    id = "mat_envs_1",
                    chapterId = "ch_envs_1",
                    title = "Multidisciplinary Nature of Environmental Studies (ENVS)",
                    type = "DETAILED_NOTES",
                    originalLanguage = "en",
                    summary = "Core ENVS foundation covering abiotic/biotic ecosystem components, ecological pyramids, trophic energy flow, and sustainable development.",
                    sectionsJson = """
                        [
                          {"heading":"1.1 Introduction to ENVS","subheading":"Scope & Multidisciplinary Approach","body":"Environmental Studies integrates biology, chemistry, earth sciences, economics, and public policy to understand natural ecosystems and human-environment sustainability."},
                          {"heading":"1.2 Ecosystem & Energy Flow","subheading":"Producers, Consumers & 10% Law","body":"Solar energy enters ecosystems via autotrophic producers and flows unidirectionally across trophic levels following Lindeman's 10% energy transfer law."}
                        ]
                    """.trimIndent(),
                    definitionsJson = """
                        [
                          {"term":"Ecosystem","definition":"A functional unit of nature where living organisms interact with one another and with their physical abiotic environment."},
                          {"term":"Sustainable Development","definition":"Development that meets present needs without compromising the ability of future generations to meet their own needs."}
                        ]
                    """.trimIndent(),
                    comparisonTableJson = """
                        {
                          "headers":["Component","Examples","Primary Role"],
                          "rows":[
                            ["Producers","Green plants, algae","Convert solar energy into biomass"],
                            ["Consumers","Herbivores, carnivores","Transfer energy across trophic tiers"],
                            ["Decomposers","Fungi, bacteria","Recycle organic nutrients back to soil"]
                          ]
                        }
                    """.trimIndent(),
                    keyPointsJson = """["Energy flow in an ecosystem is always unidirectional.","Nutrients cycle biogeochemically between biotic and abiotic pools.","Public environmental awareness is essential for biodiversity conservation."]""",
                    revisionSummary = "Remember: Energy flows one way (sun -> producers -> consumers), while nutrients recycle continuously.",
                    bnTranslation = "পরিবেশ বিদ্যা একটি বহুমুখী বিষয় যা বাস্তুতন্ত্র, জীববৈচিত্র্য এবং টেকসই উন্নয়নের নীতিগুলি নিয়ে আলোচনা করে।",
                    hiTranslation = "पर्यावरण अध्ययन एक बहुविषयक क्षेत्र है जो पारिस्थितिकी तंत्र, जैव विविधता और सतत विकास के सिद्धांतों का अध्ययन करता है।",
                    approvalStatus = "APPROVED"
                ),
                StudyMaterialEntity(
                    id = "mat_phil_1",
                    chapterId = "ch_phil_1",
                    title = "Chapter 1 : Nature of Philosophy",
                    type = "DETAILED_NOTES",
                    originalLanguage = "en",
                    summary = "Philosophy is the love of wisdom. It involves critical thinking, logical reasoning and the search for truth.",
                    sectionsJson = """
                        [
                          {"heading":"1.1 Introduction","subheading":"Love of Wisdom & Search for Truth","body":"Philosophy is the love of wisdom. It involves critical thinking, logical reasoning and the search for truth about existence, knowledge, values, reason, and reality."},
                          {"heading":"1.2 Main Features","subheading":"Core Philosophical Method","body":"Philosophical inquiry emphasizes critical thinking, logical analysis, systematic search for truth, and a universal approach to fundamental life questions."}
                        ]
                    """.trimIndent(),
                    definitionsJson = """
                        [
                          {"term":"Key Point","definition":"Philosophy helps us to think deeply about life, reality and values."},
                          {"term":"Philosophia","definition":"Derived from Greek 'philos' (love) and 'sophia' (wisdom), literally meaning love of wisdom."}
                        ]
                    """.trimIndent(),
                    comparisonTableJson = """
                        {
                          "headers":["Branch","Core Question","Focus Area"],
                          "rows":[
                            ["Metaphysics","What is reality?","Nature of being & existence"],
                            ["Epistemology","How do we know?","Sources & validity of knowledge"],
                            ["Ethics","What is right?","Moral values & human conduct"],
                            ["Logic","What is valid reasoning?","Rules of sound inference"]
                          ]
                        }
                    """.trimIndent(),
                    keyPointsJson = """["Critical thinking","Logical analysis","Search for truth","Universal approach"]""",
                    revisionSummary = "Philosophy unites Truth, Reason, and Wisdom through disciplined critical inquiry.",
                    bnTranslation = "দর্শন হলো প্রজ্ঞার প্রতি ভালোবাসা। এটি সমালোচনামূলক চিন্তা, যুক্তিপূর্ণ বিশ্লেষণ এবং সত্যের অনুসন্ধান নিয়ে গঠিত।",
                    hiTranslation = "दर्शन ज्ञान और प्रज्ञा के प्रति प्रेम है। इसमें आलोचनात्मक चिंतन, तार्किक विश्लेषण और सत्य की खोज शामिल है।",
                    approvalStatus = "APPROVED"
                )
            )
            dao.insertStudyMaterials(materials)

            val questions = listOf(
                QuestionEntity(
                    id = "q_econ_1",
                    chapterId = "ch_econ_1",
                    subjectId = "sub_econ_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "Why does a straight-line downward-sloping demand curve have different price elasticities at different points?",
                    answerText = "Price elasticity is calculated as (dQ/dP) × (P/Q). On a linear demand curve, the slope dQ/dP is constant, but the ratio P/Q falls continuously as we move down the curve—making elasticity > 1 above the midpoint, = 1 at the midpoint, and < 1 below the midpoint.",
                    explanation = "Elasticity depends on relative percentage changes (P/Q), whereas slope measures absolute changes (dP/dQ).",
                    type = "IMPORTANT",
                    isImportant = true,
                    bnQuestion = "সরলরৈখিক চাহিদা রেখার বিভিন্ন বিন্দুতে স্থিতিস্থাপকতা ভিন্ন হয় কেন?",
                    bnAnswer = "সরলরৈখিক চাহিদা রেখার ঢাল (dQ/dP) স্থির থাকলেও রেখা বরাবর নিচে নামার সাথে সাথে P/Q অনুপাত কমতে থাকে, ফলে বিভিন্ন বিন্দুতে স্থিতিস্থাপকতা পরিবর্তিত হয়।",
                    hiQuestion = "एक सीधी रेखा वाले माँग वक्र के विभिन्न बिंदुओं पर मूल्य लोच भिन्न क्यों होती है?",
                    hiAnswer = "रैखिक माँग वक्र पर ढलान स्थिर रहता है, लेकिन नीचे की ओर जाने पर P/Q अनुपात घटता जाता है, जिससे लोच बदलती है।",
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_econ_2",
                    chapterId = "ch_econ_1",
                    subjectId = "sub_econ_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "If the price of coffee increases by 10% and the quantity demanded of tea increases by 6%, what is the cross-price elasticity of demand?",
                    answerText = "+0.60 (Positive, indicating coffee and tea are substitute goods).",
                    explanation = "Cross elasticity = %ΔQ_tea / %ΔP_coffee = +6% / +10% = +0.60.",
                    type = "MCQ",
                    optionsJson = """["+0.60 (Substitutes)","-0.60 (Complements)","+1.67 (Substitutes)","-1.67 (Inferior goods)"]""",
                    correctOptionIndex = 0,
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_econ_3",
                    chapterId = "ch_econ_1",
                    subjectId = "sub_econ_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "When demand is price-inelastic (|Ed| < 1), how does a small price increase affect Total Revenue?",
                    answerText = "Total Revenue increases.",
                    explanation = "Because quantity demanded falls by a smaller percentage than the price rises, P × Q increases.",
                    type = "MCQ",
                    optionsJson = """["Total Revenue increases","Total Revenue decreases","Total Revenue remains zero","Total Revenue drops to half"]""",
                    correctOptionIndex = 0,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_econ_4",
                    chapterId = "ch_econ_1",
                    subjectId = "sub_econ_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "Distinguish between Giffen goods and Veblen goods with neat economic reasoning.",
                    answerText = "1) Giffen goods are inferior staples (e.g., coarse grain) consumed by low-income households where a price rise lowers real income so sharply that households buy more of the staple and cut costlier foods (negative income effect > substitution effect).\n2) Veblen goods are luxury status symbols (e.g., designer watches) whose desirability rises with price due to conspicuous consumption.",
                    explanation = "Both violate the standard Law of Demand, but Giffen goods are driven by poverty/income effect while Veblen goods are driven by social prestige.",
                    type = "LONG",
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_cs_1",
                    chapterId = "ch_cs_1",
                    subjectId = "sub_cs_101",
                    semesterId = "sem_ju_bsc_1",
                    courseId = "course_bsc",
                    questionText = "What is the worst-case time complexity of inserting a new node at the beginning of a singly linked list?",
                    answerText = "O(1) constant time.",
                    explanation = "You simply create the node, point newNode.next to head, and update head = newNode—no traversal needed.",
                    type = "MCQ",
                    optionsJson = """["O(1)","O(log n)","O(n)","O(n log n)"]""",
                    correctOptionIndex = 0,
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_cs_2",
                    chapterId = "ch_cs_1",
                    subjectId = "sub_cs_101",
                    semesterId = "sem_ju_bsc_1",
                    courseId = "course_bsc",
                    questionText = "Which algorithm detects a cycle in a singly linked list in O(n) time and O(1) auxiliary space?",
                    answerText = "Floyd's Tortoise and Hare (two-pointer slow/fast) algorithm.",
                    explanation = "A slow pointer moves 1 step while a fast pointer moves 2 steps; if a cycle exists, they are guaranteed to meet inside the loop.",
                    type = "MCQ",
                    optionsJson = """["Floyd's Cycle Detection","Binary Search","Bubble Sort","Dijkstra's Algorithm"]""",
                    correctOptionIndex = 0,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_cs_3",
                    chapterId = "ch_cs_1",
                    subjectId = "sub_cs_101",
                    semesterId = "sem_ju_bsc_1",
                    courseId = "course_bsc",
                    questionText = "Explain why arrays typically outperform linked lists in sequential iteration despite both having O(n) time complexity.",
                    answerText = "Arrays store elements in contiguous memory blocks, maximizing spatial CPU cache locality and hardware prefetching. Linked list nodes are scattered across heap memory, causing frequent cache misses.",
                    explanation = "Asymptotic O(n) hides constant memory-access latency differences.",
                    type = "SHORT",
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_pol_1",
                    chapterId = "ch_pol_1",
                    subjectId = "sub_pol_102",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "Which Article of the Indian Constitution empowers the Supreme Court to issue writs for enforcing Fundamental Rights?",
                    answerText = "Article 32.",
                    explanation = "Article 32 grants the Right to Constitutional Remedies directly before the Supreme Court.",
                    type = "MCQ",
                    optionsJson = """["Article 19","Article 21","Article 32","Article 356"]""",
                    correctOptionIndex = 2,
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_pol_2",
                    chapterId = "ch_pol_1",
                    subjectId = "sub_pol_102",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "Which two Fundamental Rights cannot be suspended even during a National Emergency under Article 359?",
                    answerText = "Articles 20 and 21 (Protection against arbitrary conviction and Right to Life and Personal Liberty).",
                    explanation = "Inserted by the 44th Constitutional Amendment Act, 1978.",
                    type = "MCQ",
                    optionsJson = """["Articles 14 and 15","Articles 19 and 22","Articles 20 and 21","Articles 25 and 28"]""",
                    correctOptionIndex = 2,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_acc_1",
                    chapterId = "ch_acc_1",
                    subjectId = "sub_acc_101",
                    semesterId = "sem_du_bcom_1",
                    courseId = "course_bcom",
                    questionText = "Under the Golden Rules of Accounting, how is a Nominal Account treated?",
                    answerText = "Debit all expenses and losses; Credit all incomes and gains.",
                    explanation = "Nominal accounts represent temporary income statement items closed at period-end.",
                    type = "MCQ",
                    optionsJson = """["Debit receiver, Credit giver","Debit what comes in, Credit what goes out","Debit all expenses/losses, Credit all incomes/gains","Debit liabilities, Credit assets"]""",
                    correctOptionIndex = 2,
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_phil_1",
                    chapterId = "ch_phil_1",
                    subjectId = "sub_phil_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "Philosophy is the love of :",
                    answerText = "Wisdom",
                    explanation = "Etymologically, 'Philosophy' comes from the Greek words 'philos' (love) and 'sophia' (wisdom).",
                    type = "MCQ",
                    optionsJson = """["Money","Wisdom","Power","Knowledge"]""",
                    correctOptionIndex = 1,
                    isImportant = true,
                    bnQuestion = "দর্শন কিসের প্রতি ভালোবাসা?",
                    bnAnswer = "প্রজ্ঞা (Wisdom)",
                    hiQuestion = "दर्शन किसके प्रति प्रेम है?",
                    hiAnswer = "प्रज्ञा / विवेक (Wisdom)",
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_phil_2",
                    chapterId = "ch_phil_1",
                    subjectId = "sub_phil_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "State the four main features of philosophical inquiry.",
                    answerText = "1) Critical thinking, 2) Logical analysis, 3) Search for truth, and 4) A universal approach to life, reality, and values.",
                    explanation = "These four pillars distinguish philosophical reflection from unexamined opinion.",
                    type = "IMPORTANT",
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_envs_1",
                    chapterId = "ch_envs_1",
                    subjectId = "sub_envs_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "According to Lindeman's 10% Law, how much energy is transferred from one trophic level to the next?",
                    answerText = "10% of the energy.",
                    explanation = "About 90% of energy is used in respiration/metabolic work or lost as heat at each trophic step.",
                    type = "MCQ",
                    optionsJson = """["1%","10%","50%","90%"]""",
                    correctOptionIndex = 1,
                    isImportant = true,
                    approvalStatus = "APPROVED"
                ),
                QuestionEntity(
                    id = "q_envs_2",
                    chapterId = "ch_envs_1",
                    subjectId = "sub_envs_101",
                    semesterId = "sem_cu_ba_1",
                    courseId = "course_ba",
                    questionText = "Define Sustainable Development and explain why ENVS is multidisciplinary.",
                    answerText = "Sustainable development meets present human needs without compromising future generations. ENVS is multidisciplinary because solving environmental challenges requires biology, chemistry, economics, engineering, and ethics together.",
                    explanation = "Brundtland Commission (1987) formulated the standard definition of sustainable development.",
                    type = "SHORT",
                    isImportant = true,
                    approvalStatus = "APPROVED"
                )
            )
            dao.insertQuestions(questions)

            val mockTests = listOf(
                MockTestEntity(
                    id = "test_econ_ch1",
                    title = "Microeconomics: Demand & Elasticity Quiz",
                    description = "Chapter-wise MCQ evaluation covering elasticity formulas, total revenue, and cross-price demand.",
                    scope = "CHAPTER",
                    courseId = "course_ba",
                    semesterId = "sem_cu_ba_1",
                    subjectId = "sub_econ_101",
                    chapterId = "ch_econ_1",
                    durationMinutes = 10,
                    totalMarks = 20,
                    questionIdsJson = """["q_econ_2","q_econ_3"]"""
                ),
                MockTestEntity(
                    id = "test_cs_ch1",
                    title = "Data Structures: Complexity & Linked Lists",
                    description = "Timed MCQ challenge on Big-O notation, pointer manipulation, and cycle detection.",
                    scope = "SUBJECT",
                    courseId = "course_bsc",
                    semesterId = "sem_ju_bsc_1",
                    subjectId = "sub_cs_101",
                    chapterId = "ch_cs_1",
                    durationMinutes = 15,
                    totalMarks = 20,
                    questionIdsJson = """["q_cs_1","q_cs_2"]"""
                ),
                MockTestEntity(
                    id = "test_pol_sem1",
                    title = "Semester 1 Polity & Rights Mock Exam",
                    description = "Comprehensive Semester-wise test on Fundamental Rights and Constitutional Writs.",
                    scope = "SEMESTER",
                    courseId = "course_ba",
                    semesterId = "sem_cu_ba_1",
                    subjectId = "sub_pol_102",
                    chapterId = "ch_pol_1",
                    durationMinutes = 15,
                    totalMarks = 20,
                    questionIdsJson = """["q_pol_1","q_pol_2"]"""
                ),
                MockTestEntity(
                    id = "test_full_mock",
                    title = "All-University Combined Scholarship Mock",
                    description = "Full multi-disciplinary MCQ mock test across Economics, Polity, CS, and Accounting.",
                    scope = "FULL_MOCK",
                    courseId = "course_ba",
                    semesterId = "sem_cu_ba_1",
                    subjectId = "sub_econ_101",
                    chapterId = "ch_econ_1",
                    durationMinutes = 25,
                    totalMarks = 60,
                    questionIdsJson = """["q_econ_2","q_econ_3","q_cs_1","q_cs_2","q_pol_1","q_acc_1"]"""
                ),
                MockTestEntity(
                    id = "test_phil_envs_ch1",
                    title = "Philosophy & ENVS Foundation Test",
                    description = "Chapter-wise MCQ test covering Nature of Philosophy and ENVS 10% Energy Law.",
                    scope = "CHAPTER",
                    courseId = "course_ba",
                    semesterId = "sem_cu_ba_1",
                    subjectId = "sub_phil_101",
                    chapterId = "ch_phil_1",
                    durationMinutes = 10,
                    totalMarks = 20,
                    questionIdsJson = """["q_phil_1","q_envs_1"]"""
                )
            )
            dao.insertMockTests(mockTests)

            dao.insertNotifications(
                listOf(
                    NotificationEntity(
                        id = "notif_welcome",
                        userId = "ALL",
                        title = "Welcome to EduNova®",
                        body = "Select your Course, University, and Semester to explore chapter notes, multilingual study guides, and timed mock exams.",
                        type = "SYSTEM"
                    )
                )
            )
            dao.upsertBrandingSettings(BrandingSettingsEntity())
            dao.upsertCreatorProfile(CreatorProfileEntity())
            seedExtrasIfEmpty(dao)
        }

        suspend fun seedExtrasIfEmpty(dao: ScholarDao) {
            IndiaInstitutionSeedData.seedIfMissing(dao)
            GeographyIdc1SeedData.seedIfMissing(dao)
            EnglishAec1SeedData.seedIfMissing(dao)
            BreakBreakBreakSeedData.seedIfMissing(dao)
            EnglishLiteratureQaSeedData.seedIfMissing(dao)
            HistorySeedData.seedIfMissing(dao)
            EducationCc1SeedData.seedIfMissing(dao)
            PhilosophyPdfSeedData.seedIfMissing(dao)
            PoliticalScienceSeedData.seedIfMissing(dao)
            Bangla1stSemSeedData.seedIfMissing(dao)
            EnvsCvac01SeedData.seedIfMissing(dao)
            Envs5MarksSeedData.seedIfMissing(dao)
            IndianConstitutionSeedData.seedIfMissing(dao)
            if (dao.getPreviousYearPaperCount() == 0) {
                dao.insertPreviousYearPapers(defaultPreviousYearPapers())
            }
            if (dao.getCollegeNoticeCount() == 0) {
                dao.insertCollegeNotices(defaultCollegeNotices())
            }
            CuExamRoutine2026SeedData.seedIfMissing(dao)
            if (dao.getCertificateSettings() == null) {
                dao.upsertCertificateSettings(CertificateSettingsEntity())
            }
            separateEnvsAndAecIfNeeded(dao)
        }

        /**
         * Idempotently separates the previously combined "EduNova®" subject into pure
         * Environmental Studies (ENVS) while keeping AEC1 (English) as its own independent subject.
         * Leaves the official "EduNova®" platform brand name completely unchanged.
         */
        suspend fun separateEnvsAndAecIfNeeded(dao: ScholarDao) {
            val subjects = dao.observeSubjects().first()
            subjects.firstOrNull { it.id == "sub_envs_101" }?.let { envs ->
                if (envs.code.contains("AEC", ignoreCase = true) || envs.name.contains("AEC", ignoreCase = true)) {
                    dao.insertSubject(
                        envs.copy(
                            code = "ENVS",
                            name = "Environmental Studies (ENVS)",
                            description = "CVAC ENVS01 • Ecosystems, biodiversity, natural resources, pollution control & sustainable development."
                        )
                    )
                }
            }
            dao.observeAllMaterials().first().firstOrNull { it.id == "mat_envs_1" }?.let { mat ->
                val newTitle = mat.title.replace("EduNova®", "ENVS")
                val newSummary = mat.summary.replace("Core AEC foundation", "Core ENVS foundation")
                if (newTitle != mat.title || newSummary != mat.summary) {
                    dao.updateStudyMaterial(mat.copy(title = newTitle, summary = newSummary))
                }
            }
            dao.observeAllQuestions().first().firstOrNull { it.id == "q_envs_2" }?.let { q ->
                val newText = q.questionText.replace("EduNova®", "ENVS")
                if (newText != q.questionText) {
                    dao.updateQuestion(q.copy(questionText = newText))
                }
            }
            dao.observeAllMockTests().first().firstOrNull { it.id == "test_phil_envs_ch1" }?.let { mt ->
                val newTitle = mt.title.replace("EduNova®", "ENVS")
                if (newTitle != mt.title) {
                    dao.insertMockTest(mt.copy(title = newTitle))
                }
            }
            dao.observePreviousYearPapers().first().forEach { paper ->
                if (paper.subjectId == "sub_envs_101" && paper.title.contains("EduNova®")) {
                    dao.insertPreviousYearPaper(paper.copy(title = paper.title.replace("EduNova®", "ENVS")))
                }
            }
            dao.observeCollegeNotices().first().forEach { notice ->
                val cleanedTitle = notice.title.replace("EduNova® & Core", "ENVS, AEC & Core")
                    .replace("EduNova®", "ENVS")
                val cleanedSummary = notice.summary.replace("ENVS AEC practical", "ENVS practical")
                val cleanedBody = notice.body.replace("EduNova®", "__BRAND_TOKEN__")
                    .replace("EduNova® Mandatory Paper", "ENVS Mandatory Paper")
                    .replace("EduNova® and Core", "ENVS, AEC and Core")
                    .replace("Subject Code (EduNova®)", "Subject Code (ENVS)")
                    .replace("EduNova®", "ENVS")
                    .replace("__BRAND_TOKEN__", "EduNova®")
                if (cleanedTitle != notice.title || cleanedSummary != notice.summary || cleanedBody != notice.body) {
                    dao.insertCollegeNotice(notice.copy(title = cleanedTitle, summary = cleanedSummary, body = cleanedBody))
                }
            }
        }

        private fun defaultPreviousYearPapers(): List<PreviousYearPaperEntity> = listOf(
            PreviousYearPaperEntity(
                id = "pyq_envs_2025",
                courseId = "course_ba",
                semesterId = "sem_cu_ba_1",
                subjectId = "sub_envs_101",
                year = 2025,
                title = "ENVS Semester-1 Annual Paper (2025)",
                examType = "SEMESTER_EXAM",
                language = "en",
                durationLabel = "2 Hours",
                totalMarks = 50,
                questionPaperText = """
                    GROUP A — Short Objective Questions (2 x 5 = 10 Marks)
                    1. Define Ecosystem and name its two primary structural components.
                    2. State Lindeman's 10% energy transfer law with an example food chain.
                    3. What is an ecological hotspot? Name two biodiversity hotspots in India.
                    4. Differentiate between renewable and non-renewable energy resources.
                    5. Expand BOD and explain what high BOD indicates in river water.

                    GROUP B — Analytical Questions (5 x 4 = 20 Marks)
                    6. Explain pyramid of energy, pyramid of biomass, and why the energy pyramid is always upright.
                    7. Compare In-situ and Ex-situ biodiversity conservation strategies with Indian examples.
                    8. Describe major causes and control measures of urban air pollution and acid rain.

                    GROUP C — Long Essay Question (20 Marks)
                    9. Discuss the concept of Sustainable Development and the role of environmental awareness in protecting the Sundarbans biosphere.
                """.trimIndent(),
                answerKeyText = """
                    1. An ecosystem is a functional unit of nature combining biotic organisms and abiotic physical factors (sunlight, water, soil, temperature).
                    2. Lindeman's 10% Law: Only ~10% of chemical energy at one trophic level passes to the next level; ~90% is spent on respiration and heat.
                    3. Biodiversity hotspots are regions with high species endemism under severe threat (e.g., Eastern Himalayas and Western Ghats).
                    4. Renewable resources regenerate naturally (solar, wind); non-renewable resources deplete on use (coal, petroleum).
                    5. BOD (Biochemical Oxygen Demand): High BOD means heavy organic pollution and low dissolved oxygen for aquatic life.
                    6–9. Model Solutions highlight upright energy pyramids, National Parks/Biosphere Reserves vs. Seed Banks/Botanical Gardens, SO2/NOx emission control, and community mangrove conservation in the Sundarbans.
                """.trimIndent(),
                importantQuestionsJson = """["Explain Lindeman's 10% Energy Law with diagram.","Distinguish between In-situ and Ex-situ conservation.","Write a note on Sundarbans mangrove ecosystem & biodiversity threats.","What are greenhouse gases and sustainable climate action steps?"]"""
            ),
            PreviousYearPaperEntity(
                id = "pyq_envs_2024_bn",
                courseId = "course_ba",
                semesterId = "sem_cu_ba_1",
                subjectId = "sub_envs_101",
                year = 2024,
                title = "পরিবেশ বিদ্যা (ENVS) সেমিস্টার-১ প্রশ্নপত্র (২০২৪)",
                examType = "SEMESTER_EXAM",
                language = "bn",
                durationLabel = "২ ঘণ্টা",
                totalMarks = 50,
                questionPaperText = """
                    বিভাগ ক — সংক্ষিপ্ত প্রশ্ন (২ × ৫ = ১০ নম্বর)
                    ১. বাস্তুতন্ত্র (Ecosystem) কাকে বলে? উৎপাদক ও বিয়োজকের ভূমিকা লেখো।
                    ২. লিন্ডেম্যানের ১০ শতাংশ শক্তির সূত্রটি সংক্ষেপে ব্যাখ্যা করো।
                    ৩. ভারতের দুটি জীববৈচিত্র্য হটস্পটের নাম উল্লেখ করো।
                    ৪. গ্রিনহাউস প্রভাব সৃষ্টিকারী দুটি প্রধান গ্যাসের নাম লেখো।
                    ৫. চিপকো আন্দোলন কী এবং এটি কেন বিখ্যাত?

                    বিভাগ খ — রচনাধর্মী প্রশ্ন (১০ × ৪ = ৪০ নম্বর)
                    ৬. ইন-সিটু (In-situ) এবং এক্স-সিটু (Ex-situ) জীববৈচিত্র্য সংরক্ষণের পার্থক্য উদাহরণসহ আলোচনা করো।
                    ৭. জল দূষণ ও বায়ু দূষণ নিয়ন্ত্রণের কার্যকরী উপায়গুলি বর্ণনা করো।
                """.trimIndent(),
                answerKeyText = """
                    ১. বাস্তুতন্ত্র হলো পরিবেশের সজীব (জৈব) ও নির্জীব (অজৈব) উপাদানের পারস্পরিক ক্রিয়াশীল ব্যবস্থা। সবুজ উদ্ভিদ উৎপাদক এবং ছত্রাক/ব্যাকটেরিয়া বিয়োজক হিসেবে কাজ করে।
                    ২. একটি পুষ্টিস্তর থেকে পরবর্তী পুষ্টিস্তরে মাত্র ১০% শক্তি স্থানান্তরিত হয়; বাকি ৯০% শ্বসন ও তাপ হিসেবে ব্যয় হয়।
                    ৩. পূর্ব হিমালয় এবং পশ্চিমঘাট পর্বতমালা।
                    ৪. কার্বন ডাই-অক্সাইড (CO2) এবং মিথেন (CH4)।
                    ৫. ১৯৭৩ সালে উত্তরাখণ্ডে গাছ কাটা রুখতে পরিবেশ রক্ষার অহিংস গণআন্দোলন।
                    ৬–৭. জাতীয় উদ্যান ও অভয়ারণ্য হলো ইন-সিটু সংরক্ষণ; চিড়িয়াখানা ও বীজ ব্যাংক হলো এক্স-সিটু সংরক্ষণ।
                """.trimIndent(),
                importantQuestionsJson = """["বাস্তুতন্ত্রে শক্তি প্রবাহ সর্বদা একমুখী কেন?","ইন-সিটু ও এক্স-সিটু সংরক্ষণের পার্থক্য লেখো।","টেকসই উন্নয়নের (Sustainable Development) মূল লক্ষ্য কী?"]"""
            ),
            PreviousYearPaperEntity(
                id = "pyq_phil_2025",
                courseId = "course_ba",
                semesterId = "sem_cu_ba_1",
                subjectId = "sub_phil_101",
                year = 2025,
                title = "Philosophy (PHIL-101) Semester-1 Question Paper (2025)",
                examType = "SEMESTER_EXAM",
                language = "en",
                durationLabel = "3 Hours",
                totalMarks = 65,
                questionPaperText = """
                    Section I — Short Answers (5 x 3 = 15 Marks)
                    1. What is the etymological meaning of 'Philosophy'?
                    2. Distinguish between Metaphysics and Epistemology.
                    3. Mention the three pillars of logical reasoning.

                    Section II — Essay Questions (25 x 2 = 50 Marks)
                    4. Discuss the nature and scope of Philosophy with special reference to Indian and Western traditions.
                    5. Explain Rationalism vs. Empiricism as competing theories of knowledge.
                """.trimIndent(),
                answerKeyText = """
                    1. Derived from Greek 'Philos' (love) + 'Sophia' (wisdom) — Love of Wisdom.
                    2. Metaphysics examines the ultimate nature of reality and existence, whereas Epistemology studies the sources, limits, and validity of knowledge.
                    3. Deduction, Induction, and Critical Evaluation of Premises.
                    4–5. Indian philosophy (Darshana) emphasizes direct realization alongside Nyaya logic; Western tradition traces from Socratic inquiry through Descartes (Rationalism) and Locke/Hume (Empiricism) to Kant's synthesis.
                """.trimIndent(),
                importantQuestionsJson = """["Compare Metaphysics, Epistemology, and Ethics.","Explain Descartes' Rationalism vs. Locke's Empiricism.","Define Indian concept of Darshana."]"""
            ),
            PreviousYearPaperEntity(
                id = "pyq_econ_2024",
                courseId = "course_ba",
                semesterId = "sem_cu_ba_1",
                subjectId = "sub_econ_101",
                year = 2024,
                title = "Microeconomics (ECON-101) University Paper (2024)",
                examType = "SEMESTER_EXAM",
                language = "en",
                durationLabel = "3 Hours",
                totalMarks = 65,
                questionPaperText = """
                    1. State the Law of Demand and explain why the demand curve slopes downward. (10)
                    2. Derive why a straight-line demand curve has varying price elasticity along its length. (15)
                    3. Distinguish between Giffen goods and Veblen goods using income and substitution effects. (15)
                    4. Explain Consumer Surplus using Marshallian marginal utility analysis. (15)
                """.trimIndent(),
                answerKeyText = """
                    1. Inverse price-quantity relation ceteris paribus, driven by diminishing marginal utility, substitution effect, and income effect.
                    2. PED = (dQ/dP) * (P/Q). Slope dQ/dP stays constant along a line while P/Q falls from infinity at the vertical intercept to 0 at the horizontal intercept.
                    3. Giffen goods involve strong negative income effect for inferior staples; Veblen goods involve prestige pricing.
                    4. Consumer Surplus = Willingness to pay minus market price paid (area below demand curve and above price line).
                """.trimIndent(),
                importantQuestionsJson = """["Prove that straight-line demand elasticity varies at every point.","Explain Income Effect vs. Substitution Effect for Giffen Goods.","Numerical problem on Cross-Price Elasticity."]"""
            ),
            PreviousYearPaperEntity(
                id = "pyq_envs_2023_hi",
                courseId = "course_ba",
                semesterId = "sem_cu_ba_1",
                subjectId = "sub_envs_101",
                year = 2023,
                title = "पर्यावरण अध्ययन (ENVS) मॉडल प्रश्नपत्र (२०२३)",
                examType = "MODEL_PAPER",
                language = "hi",
                durationLabel = "2 घंटे",
                totalMarks = 50,
                questionPaperText = """
                    खंड अ — अति लघु उत्तरीय प्रश्न (10 अंक)
                    1. पारिस्थितिकी तंत्र के जैविक और अजैविक घटकों के नाम लिखिए।
                    2. सतत विकास (Sustainable Development) की परिभाषा दीजिए।

                    खंड ब — दीर्घ उत्तरीय प्रश्न (40 अंक)
                    3. ऊर्जा के 10% नियम और खाद्य श्रृंखला के महत्व को स्पष्ट कीजिए।
                    4. जैव विविधता संरक्षण के प्रमुख तरीकों का वर्णन कीजिए।
                """.trimIndent(),
                answerKeyText = """
                    1. जैविक घटक: उत्पादक, उपभोक्ता, अपघटक। अजैविक घटक: सूर्य का प्रकाश, जल, वायु, मृदा।
                    2. सतत विकास वह विकास है जो भविष्य की पीढ़ियों की आवश्यकताओं से समझौता किए बिना वर्तमान आवश्यकताओं को पूरा करता है।
                    3–4. खाद्य श्रृंखला में प्रत्येक पोषी स्तर पर केवल 10% ऊर्जा आगे बढ़ती है। जैव विविधता संरक्षण इन-सीटू और एक्स-सीटू विधियों से किया जाता है।
                """.trimIndent(),
                importantQuestionsJson = """["खाद्य श्रृंखला और खाद्य जाल में अंतर स्पष्ट करें।","जैव विविधता हॉटस्पॉट से आप क्या समझते हैं?"]"""
            ),
            PreviousYearPaperEntity(
                id = "pyq_cs_2024",
                courseId = "course_bsc",
                semesterId = "sem_ju_bsc_1",
                subjectId = "sub_cs_101",
                year = 2024,
                title = "Data Structures (CS-101) Semester Exam (2024)",
                examType = "SEMESTER_EXAM",
                language = "en",
                durationLabel = "3 Hours",
                totalMarks = 70,
                questionPaperText = """
                    1. Define Big-O, Omega, and Theta asymptotic notations with formal bounds. (15)
                    2. Write an algorithm to detect a cycle in a singly linked list using O(1) space. (15)
                    3. Compare arrays vs. linked lists in terms of memory allocation and CPU cache locality. (20)
                    4. Convert infix expression (A+B)*C-D into postfix using a stack. (20)
                """.trimIndent(),
                answerKeyText = """
                    1. Big-O gives asymptotic upper bound, Omega gives lower bound, and Theta gives tight bound.
                    2. Floyd's Tortoise and Hare slow/fast pointer algorithm runs in O(n) time and O(1) space.
                    3. Arrays occupy contiguous memory enabling O(1) indexing and superior CPU cache hits; linked lists support O(1) insertion/deletion at known nodes.
                    4. Postfix expression: AB+C*D-.
                """.trimIndent(),
                importantQuestionsJson = """["Explain Floyd's cycle detection algorithm.","Why do arrays outperform linked lists during sequential traversal?","Write stack-based infix to postfix conversion steps."]"""
            )
        )

        private fun defaultCollegeNotices(): List<CollegeNoticeEntity> {
            val now = System.currentTimeMillis()
            val dayMs = 86_400_000L
            return listOf(
                CuExamRoutine2026SeedData.buildNoticeEntity(),
                CollegeNoticeEntity(
                    id = "notice_exam_routine_sem1",
                    title = "Semester-I ENVS, AEC & Core Examination Routine Published",
                    category = "EXAM_ROUTINE",
                    summary = "Theory and Internal Assessment schedule for BA, BSc, and BCom 1st Semester students across colleges & universities.",
                    body = """
                        Attention 1st Semester Students (BA / BSc / BCom):

                        The University of Calcutta Semester-I ENVS, AEC and Core subject examinations will be conducted according to the following schedule:
                        • ENVS Mandatory Paper: Monday, 11:00 AM – 1:00 PM (Main Building Halls 1–4)
                        • AEC (English) Paper: Tuesday, 11:00 AM – 1:00 PM (Main Building Halls 1–4)
                        • Philosophy (PHIL-101): Wednesday, 10:00 AM – 1:00 PM
                        • Introductory Microeconomics (ECON-101): Friday, 10:00 AM – 1:00 PM
                        • Indian Constitutional Law (POLS-102): Monday (Next Week), 10:00 AM – 1:00 PM

                        Students must carry their University Admit Card and College ID Card 30 minutes prior to commencement.
                    """.trimIndent(),
                    courseId = "ALL",
                    semesterId = "sem_cu_ba_1",
                    isPinned = true,
                    publishedBy = "Examination Cell • EduNova®",
                    publishedAt = now - dayMs
                ),
                CollegeNoticeEntity(
                    id = "notice_holiday_winter",
                    title = "Campus Holiday Notice — Academic Recess & Republic Day",
                    category = "HOLIDAY",
                    summary = "Regular classroom lectures remain suspended during scheduled college recess; digital library and mock tests remain open 24/7.",
                    body = """
                        It is hereby notified for all students, faculty, and staff members that regular classes will remain closed on scheduled public and institutional holidays.

                        During the holiday break, students are encouraged to complete pending ENVS & AEC chapters, listen to Audio Learning summaries, and practice Mock Tests to earn Semester Readiness Certificates.
                    """.trimIndent(),
                    courseId = "ALL",
                    semesterId = "ALL",
                    isPinned = false,
                    publishedBy = "Academic Desk • EduNova®",
                    publishedAt = now - 2 * dayMs
                ),
                CollegeNoticeEntity(
                    id = "notice_aec_project_pdf",
                    title = "PDF Guidelines: ENVS Field Visit Report & Project Submission",
                    category = "PDF_NOTICE",
                    summary = "Mandatory formatting instructions, biodiversity field logbook template, and submission deadline for ENVS practical evaluation.",
                    body = """
                        All 1st Semester students appearing in ENVS must prepare a brief local biodiversity or waste-management observation report (5–8 pages).

                        Key Requirements:
                        1. Cover Page with College Name, Roll Number, Registration Number, and Subject Code (ENVS).
                        2. Field Observation Summary covering local flora, water conservation, or sustainable campus practices.
                        3. Submit PDF or handwritten logbook to the Department Office before the end of the month.

                        Tap 'View PDF Notice' below to inspect or save the formatted notice circular.
                    """.trimIndent(),
                    courseId = "course_ba",
                    semesterId = "sem_cu_ba_1",
                    isPinned = true,
                    publishedBy = "Department of Environmental Studies",
                    publishedAt = now - 3 * dayMs
                ),
                CollegeNoticeEntity(
                    id = "notice_scholarship_announcement",
                    title = "Important Announcement: Library Card Renewal & Mock Test Merit Badges",
                    category = "ANNOUNCEMENT",
                    summary = "Central library smart card renewal window open and top mock test performers recognized with digital Merit Certificates.",
                    body = """
                        Students are informed that Central Library card verification for 1st and 2nd Semester batches is open on weekdays between 11:30 AM and 3:30 PM.

                        Additionally, students scoring 50% or higher on ENVS or AEC Mock Tests or completing subject chapters automatically unlock verifiable Merit Certificates in the Achievements & Certificates section.
                    """.trimIndent(),
                    courseId = "ALL",
                    semesterId = "ALL",
                    isPinned = false,
                    publishedBy = "Academic Helpdesk",
                    publishedAt = now - 5 * dayMs
                )
            )
        }
    }
}
