package com.example.data

object CourseSeedData {
    const val TEACHER_NAME = "المدرس عبد الرحمن محمد"
    const val COURSE_SUBTITLE = "منصة جامعية تعليمية"
    const val TEACHER_UNIVERSITY = "خريج جامعة حمص"
    const val TEACHER_GPA = "بمعدل +85 (امتياز)"
    const val TEACHER_CITY = "حماة (سوريا)"
    const val TEACHER_LEVELS = "البكالوريا، الصف التاسع، ومختلف المراحل الدراسية والجامعية"
    const val WHATSAPP_DISPLAY = "0930182487"
    const val WHATSAPP_URL = "https://wa.me/963930182487"
    const val DEFAULT_COUNTDOWN_TITLE = "الامتحانات النظرية — الفصل الثاني"

    fun defaultCountdownEpochMs(): Long =
        System.currentTimeMillis() + (18L * 86_400_000L) + (5L * 3_600_000L)

    val years: List<AcademicYear> = listOf(
        AcademicYear("y1", "السنة الأولى", "الأساسيات والمقررات التمهيدية"),
        AcademicYear("y2", "السنة الثانية", "المقررات التخصصية الأولى"),
        AcademicYear("y3", "السنة الثالثة", "الفيزياء الحديثة والصلبة"),
        AcademicYear("y4", "السنة الرابعة", "المشاريع والمقررات المتقدمة")
    )

    val subjects: List<Subject> = listOf(
        Subject("s_ss2", "y3", "فيزياء الجسم الصلب (2)", "عبد الرحمن محمد"),
        Subject("s_qm", "y3", "ميكانيك الكم (2)", "قسم الفيزياء")
    )

    val lectures: List<Lecture> = listOf(
        Lecture(
            id = "l1",
            subjectId = "s_ss2",
            order = 1,
            title = "المحاضرة الأولى — الحركة الإلكترونية والعزوم المغناطيسية",
            duration = "28 دقيقة",
            quiz = listOf(
                QuizQuestion(
                    statement = "العزم المغناطيسي للذرة عكسية المغنطة يكون سالباً.",
                    statementIsTrue = false,
                    wrongWord = "سالباً",
                    correction = "معدوماً (μ = 0)، أما الطواعية χ فهي السالبة"
                ),
                QuizQuestion(
                    statement = "تأخذ المواد طردية المغنطة طواعية مغناطيسية موجبة وصغيرة وتابعة لدرجة الحرارة.",
                    statementIsTrue = true
                ),
                QuizQuestion(
                    statement = "تتعادل العزوم المغناطيسية للإلكترونات المفردة في المواد عكسية المغنطة.",
                    statementIsTrue = false,
                    wrongWord = "المفردة",
                    correction = "المتزاوجة"
                )
            )
        ),
        Lecture(
            id = "l2",
            subjectId = "s_ss2",
            order = 2,
            title = "المحاضرة الثانية — تردد لارمور والمغناطيسية العكسية",
            duration = "34 دقيقة",
            quiz = listOf(
                QuizQuestion(
                    statement = "يُعتبر الأرغون (Ar) مادة طردية المغنطة.",
                    statementIsTrue = false,
                    wrongWord = "طردية",
                    correction = "عكسية"
                ),
                QuizQuestion(
                    statement = "الطواعية العكسية سالبة دوماً ومستقلة عن شدة الحقل وعن درجة الحرارة.",
                    statementIsTrue = true
                )
            )
        ),
        Lecture(
            id = "l3",
            subjectId = "s_ss2",
            order = 3,
            title = "المحاضرة الثالثة — لانجفان وكوري وكوري-فايس",
            duration = "39 دقيقة",
            quiz = listOf(
                QuizQuestion(
                    statement = "عندما لا يوجد تأثير متبادل بين العزوم الذرية فإن قانون كوري يُختزل إلى قانون كوري-فايس.",
                    statementIsTrue = false,
                    wrongWord = "كوري-فايس",
                    correction = "كوري"
                ),
                QuizQuestion(
                    statement = "عندما تكون θ في قانون كوري-فايس سالبة فإن الحقل الجزيئي يعاكس الحقل المطبق ويسعى لزيادة الطواعية χ.",
                    statementIsTrue = false,
                    wrongWord = "لزيادة",
                    correction = "لإنقاص"
                )
            )
        ),
        Lecture(
            id = "l4",
            subjectId = "s_ss2",
            order = 4,
            title = "المحاضرتان 6 و7 — فايس، نيل، والفريّتية",
            duration = "41 دقيقة",
            quiz = listOf(
                QuizQuestion(
                    statement = "تفقد المواد الفريّتية تمغنطها التلقائي فوق درجة حرارة كوري.",
                    statementIsTrue = false,
                    wrongWord = "كوري",
                    correction = "نيل (TN)"
                ),
                QuizQuestion(
                    statement = "تزداد الطواعية في المواد الحديدية المضادة برفع الحرارة حتى تبلغ ذروتها عند درجة نيل ثم تنقص.",
                    statementIsTrue = true
                )
            )
        ),
        Lecture(
            id = "l5",
            subjectId = "s_ss2",
            order = 5,
            title = "المحاضرتان 8 و9 — الناقلية الفائقة وأثر مايسنر",
            duration = "45 دقيقة",
            quiz = listOf(
                QuizQuestion(
                    statement = "يمتلك الناقل الفائق من النمط الأول حقلين حرجين Bc1 و Bc2.",
                    statementIsTrue = false,
                    wrongWord = "الأول",
                    correction = "الثاني"
                ),
                QuizQuestion(
                    statement = "في الناقل الفائق تنعدم المقاومة الكهربائية تماماً ويُطرد الحقل المغناطيسي داخله بفعل أثر مايسنر.",
                    statementIsTrue = true
                )
            )
        ),
        Lecture(
            id = "l6",
            subjectId = "s_ss2",
            order = 6,
            title = "المحاضرتان 12 و13 — نظرية BCS ونفق جوزيفسون",
            duration = "38 دقيقة",
            quiz = listOf(
                QuizQuestion(
                    statement = "يمثل المجال الطاقي المحظور Eg = 2Δ الطاقة المطلوبة لكسر زوج كوبر عند الصفر المطلق.",
                    statementIsTrue = true
                ),
                QuizQuestion(
                    statement = "تتألف وصلة جوزيفسون من ناقل فائق ومعدن وناقل فائق.",
                    statementIsTrue = false,
                    wrongWord = "ومعدن",
                    correction = "وعازل"
                )
            )
        )
    )
}
