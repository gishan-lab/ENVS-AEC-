package com.example.domain

import com.example.data.local.*
import org.json.JSONArray

/**
 * Pure domain helpers for the All-College & University cascading academic hierarchy
 * and strict syllabus/content separation so different universities never mix accidentally.
 */
object AcademicScopeHelper {

    fun parseCsvIds(csv: String): Set<String> =
        csv.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

    fun parseJsonStringList(json: String): List<String> {
        if (json.isBlank() || json == "[]") return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun toJsonStringArray(values: Collection<String>): String {
        val arr = JSONArray()
        values.map { it.trim() }.filter { it.isNotEmpty() }.distinct().forEach { arr.put(it) }
        return arr.toString()
    }

    fun universitiesForState(
        universities: List<UniversityEntity>,
        stateId: String
    ): List<UniversityEntity> {
        if (stateId.isBlank()) return universities.sortedBy { it.name.lowercase() }
        return universities
            .filter { it.stateId == stateId }
            .sortedBy { it.name.lowercase() }
    }

    fun collegesForUniversity(
        colleges: List<CollegeEntity>,
        universityId: String,
        stateId: String = ""
    ): List<CollegeEntity> {
        return colleges
            .filter { col ->
                val matchesUniv = universityId.isBlank() || col.universityId == universityId
                val matchesState = stateId.isBlank() || col.stateId == stateId
                matchesUniv && matchesState
            }
            .sortedBy { it.name.lowercase() }
    }

    fun coursesForInstitution(
        courses: List<CourseEntity>,
        university: UniversityEntity?,
        college: CollegeEntity?
    ): List<CourseEntity> {
        val collegeSet = college?.supportedCourseIdsCsv?.let(::parseCsvIds).orEmpty()
        val univSet = university?.supportedCourseIdsCsv?.let(::parseCsvIds).orEmpty()
        val filtered = when {
            collegeSet.isNotEmpty() -> courses.filter { it.id in collegeSet }
            univSet.isNotEmpty() -> courses.filter { it.id in univSet }
            else -> courses
        }
        return filtered.ifEmpty { courses }.sortedBy { it.orderIndex }
    }

    fun semestersForUniversity(
        semesters: List<SemesterEntity>,
        universityId: String
    ): List<SemesterEntity> {
        if (universityId.isBlank()) return semesters.sortedBy { it.number }
        return semesters
            .filter { it.universityId == universityId }
            .sortedBy { it.number }
    }

    fun subjectsForSemester(
        subjects: List<SubjectEntity>,
        semesterId: String
    ): List<SubjectEntity> {
        if (semesterId.isBlank()) return emptyList()
        return subjects
            .filter { it.semesterId == semesterId }
            .sortedBy { it.name.lowercase() }
    }

    /**
     * Strict separation check:
     * - `"ALL"` (or blank) content is shared platform-wide.
     * - University-scoped content matches only students in that exact university.
     * - College-scoped content matches only students in that exact college.
     */
    fun matchesInstitutionScope(
        contentUniversityId: String,
        contentCollegeId: String,
        studentUniversityId: String,
        studentCollegeId: String
    ): Boolean {
        val uScope = contentUniversityId.trim()
        val cScope = contentCollegeId.trim()
        val matchesUniv = uScope.isEmpty() || uScope.equals("ALL", ignoreCase = true) ||
            (studentUniversityId.isNotBlank() && uScope == studentUniversityId)
        val matchesCollege = cScope.isEmpty() || cScope.equals("ALL", ignoreCase = true) ||
            (studentCollegeId.isNotBlank() && cScope == studentCollegeId)
        return matchesUniv && matchesCollege
    }

    fun scopeBadgeLabel(
        contentUniversityId: String,
        contentCollegeId: String,
        universities: List<UniversityEntity>,
        colleges: List<CollegeEntity>
    ): String {
        val uScope = contentUniversityId.trim()
        val cScope = contentCollegeId.trim()
        if (cScope.isNotEmpty() && !cScope.equals("ALL", ignoreCase = true)) {
            return colleges.find { it.id == cScope }?.shortCode
                ?: colleges.find { it.id == cScope }?.name
                ?: "College Only"
        }
        if (uScope.isNotEmpty() && !uScope.equals("ALL", ignoreCase = true)) {
            return universities.find { it.id == uScope }?.shortCode
                ?: universities.find { it.id == uScope }?.name
                ?: "University Only"
        }
        return "All Colleges"
    }
}
