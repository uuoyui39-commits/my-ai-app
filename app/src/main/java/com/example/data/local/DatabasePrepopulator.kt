package com.example.data.local

import com.example.data.local.dao.AppDao
import com.example.data.local.entity.*

object DatabasePrepopulator {

    suspend fun populateInitialData(dao: AppDao) {
        // 1. Admin & Students
        val admin = UserEntity(
            id = "admin_dahaji",
            fullName = "الأستاذ أحمد الدهاجي",
            email = "ahmed.dahaji@dahajiphysics.iq",
            passwordHash = "admin12345",
            role = "admin",
            avatarUrl = "",
            phoneNumber = "+964 770 123 4567",
            governorate = "بغداد",
            grade = "المشرف العام والمدرس الأول للفيزياء",
            isActive = true
        )
        val studentDemo1 = UserEntity(
            id = "student_ali",
            fullName = "علي حيدر الكرخي",
            email = "student@gmail.com",
            passwordHash = "123456",
            role = "student",
            avatarUrl = "",
            phoneNumber = "+964 780 987 6543",
            governorate = "بغداد - الكرخ",
            grade = "السادس الإعدادي (العلمي)",
            isActive = true
        )
        val studentDemo2 = UserEntity(
            id = "student_fatima",
            fullName = "فاطمة محمد الزبيدي",
            email = "fatima.z@gmail.com",
            passwordHash = "123456",
            role = "student",
            avatarUrl = "",
            phoneNumber = "+964 771 445 6677",
            governorate = "البصرة",
            grade = "السادس الإعدادي (العلمي)",
            isActive = true
        )
        val studentDemo3 = UserEntity(
            id = "student_yousef",
            fullName = "يوسف عمار البغدادي",
            email = "yousef.a@gmail.com",
            passwordHash = "123456",
            role = "student",
            avatarUrl = "",
            phoneNumber = "+964 750 332 1199",
            governorate = "أربيل",
            grade = "السادس الإعدادي (العلمي)",
            isActive = true
        )
        dao.insertUser(admin)
        dao.insertUser(studentDemo1)
        dao.insertUser(studentDemo2)
        dao.insertUser(studentDemo3)

        // 2. The 8 Chapters of Iraqi 6th Grade Physics
        val chapters = listOf(
            ChapterEntity(
                id = "ch_1",
                number = 1,
                title = "الفصل الأول: المتسعات",
                description = "دراسة شاملة للمتسعة ذات الصفيحتين المتوازيتين، العازل الكهربائي، ربط التوالي والتوازي، ودائرة الشحن والتفريغ.",
                orderIndex = 1,
                totalHours = 14,
                iconName = "flash"
            ),
            ChapterEntity(
                id = "ch_2",
                number = 2,
                title = "الفصل الثاني: الحث الكهرومغناطيسي",
                description = "اكتشاف فرداي، القوة الدافعة الكهربائية الحركية، الفيض المغناطيسي، قانون لنز، والحث الذاتي والمتبادل.",
                orderIndex = 2,
                totalHours = 18,
                iconName = "magnet"
            ),
            ChapterEntity(
                id = "ch_3",
                number = 3,
                title = "الفصل الثالث: دوائر التيار المتناوب",
                description = "دراسة المقاومة الصرفة، المحث الصرف، المتسعة الصرفة، دوائر التوالي والتوازي RLC، والرنين الكهربائي وعامل القدرة.",
                orderIndex = 3,
                totalHours = 20,
                iconName = "wave"
            ),
            ChapterEntity(
                id = "ch_4",
                number = 4,
                title = "الفصل الرابع: البصريات الفيزيائية",
                description = "طبيعة الضوء، تداخل الموجات الضوئية، تجربة شق يونك، حيود الضوء، استقطاب الضوء واستطارة الضوء.",
                orderIndex = 4,
                totalHours = 10,
                iconName = "lens"
            ),
            ChapterEntity(
                id = "ch_5",
                number = 5,
                title = "الفصل الخامس: الفيزياء الحديثة",
                description = "إشعاع الجسم الأسود، فرضية بلانك، الظاهرة الكهروضوئية لأينشتاين، موجات دي برولي، ومبدأ اللادقة لهايزنبرغ.",
                orderIndex = 5,
                totalHours = 12,
                iconName = "quantum"
            ),
            ChapterEntity(
                id = "ch_6",
                number = 6,
                title = "الفصل السادس: إلكترونيات الحالة الصلبة",
                description = "حزم الطاقة في المواد، أشباه الموصلات النقية والمشوبة من النوعين n و p، الثنائي البلوري p-n وتطبيقاته.",
                orderIndex = 6,
                totalHours = 8,
                iconName = "chip"
            ),
            ChapterEntity(
                id = "ch_7",
                number = 7,
                title = "الفصل السابع: أطياف الذرة والليزر",
                description = "النماذج الذرية، طيف ذرة الهيدروجين، سلاسل الانبعاث، الأشعة السينية وتأثير كومبتن، وتوليد الليزر وتطبيقاته.",
                orderIndex = 7,
                totalHours = 10,
                iconName = "laser"
            ),
            ChapterEntity(
                id = "ch_8",
                number = 8,
                title = "الفصل الثامن: الفيزياء النووية",
                description = "خواص النواة، طاقة الربط النووي ومكافئ الكتلة، الإشعاعات الطبيعية (ألفا، بيتا، غاما)، والتفاعلات النووية والانشطار.",
                orderIndex = 8,
                totalHours = 9,
                iconName = "nuclear"
            )
        )
        dao.insertChapters(chapters)

        // 3. Topics for Chapter 1 & Chapter 2
        val topics = listOf(
            TopicEntity(
                id = "top_1_1",
                chapterId = "ch_1",
                title = "الموصل الكروي المنفرد والمتسعة ذات الصفيحتين المتوازيتين",
                summary = "مفهوم السعة الكهربائية والعوامل المؤثرة على خزن الشحنة في الموصل المنفرد والمتسعة.",
                content = """
                    الموصل الكروي المنفرد المعزول يمكنه خزن كمية محددة من الشحنات الكهربائية؛ لأن الاستمرار في إضافة الشحنات يؤدي إلى زيادة جهده V على بعد r من مركزه، وبالتالي يزداد فرق الجهد الكهربائي بينه وبين الهواء المحيط، مما يؤدي إلى حدوث تفريغ كهربائي عند وصول المجال الكهربائي إلى حد قوة العزل الكهربائي للهواء (حوالي 3x10^6 V/m).
                    
                    لذلك تم ابتكار جهاز لتخزين مقادير كبيرة من الشحنات والطاقة الكهربائية وهو (المتسعة)، وتتألف من زوج أو أكثر من الصفائح الموصلة يفصل بينها عازل (الفراغ أو الهواء أو مادة عازلة أخرى).
                    
                    سعة المتسعة C: هي النسبة بين الشحنة المختزنة Q على أي من صفيحتيها إلى مقدار فرق الجهد الكهربائي ΔV بينهما:
                    C = Q / ΔV
                    ووحدتها في النظام الدولي هي الفاراد (Farad).
                """.trimIndent(),
                orderIndex = 1,
                estimatedMinutes = 20,
                keyFormulas = "C = Q / ΔV  |  1 Farad = 1 Coulomb / 1 Volt",
                ministerialNotes = "سؤال وزاري متكرر: نادراً ما يُستعمل الموصل الكروي المنفرد المعزول لتخزين الشحنات الكهربائية؟ علل ذلك."
            ),
            TopicEntity(
                id = "top_1_2",
                chapterId = "ch_1",
                title = "العازل الكهربائي وتأثيره على سعة المتسعة ومجالها",
                summary = "المواد العازلة القطبية وغير القطبية، وثابت العزل الكهربائي k، وقوة العزل الكهربائي.",
                content = """
                    تقسم المواد العازلة كهربائياً إلى نوعين رئيسيين:
                    1. عوازل قطبية (مثل الماء النقي): تمتلك جزيئاتها عزوم ثنائية القطب كهربائية دائمة، ويكون التباعد بين مركزي شحنتيها الموجبة والسالبة ثابتاً. عند إدخالها بين صفيحتي متسعة مشحونة، يصطف معظم الدايبولات بموازاة خطوط المجال الكهربائي الخارجي المؤثر E، فيتولد مجال كهربائي داخل العازل Ed يعاكس المجال المؤثر، مما يقلل المجال المحصل:
                    Ek = E - Ed
                    
                    2. عوازل غير قطبية (مثل الزجاج والبوليثيلين): لا تمتلك جزيئاتها عزوم دائمية، لكن عند وضعها في مجال كهربائي تكتسب عزوماً مؤقتة بطريقة الحث الكهربائي، فتظهر شحنات سطحية موجبة وسالبة على وجهي العازل تولد مجالاً Ed معاكساً.
                    
                    ثابت العزل الكهربائي k: النسبة بين سعة المتسعة بوجود العازل Ck إلى سعتها بوجود الفراغ C:
                    k = Ck / C
                """.trimIndent(),
                orderIndex = 2,
                estimatedMinutes = 30,
                keyFormulas = "Ek = E - Ed  |  Ck = k · C  |  ΔVk = ΔV / k (للمتسعة المفصولة)",
                ministerialNotes = "ملاحظة وزارية حاسمة: تأكد هل المتسعة متصلة بالمصدر (ΔV ثابت) أم مفصولة عن المصدر (Q ثابتة) قبل تطبيق قوانين العازل!"
            ),
            TopicEntity(
                id = "top_1_3",
                chapterId = "ch_1",
                title = "العوامل المؤثرة في مقدار سعة المتسعة ذات الصفيحتين المتوازيتين",
                summary = "المساحة المتقابلة للصفيحتين A، البعد بين الصفيحتين d، ونوع الوسط العازل.",
                content = """
                    تعتمد سعة المتسعة ذات الصفيحتين المتوازيتين على ثلاثة عوامل فيزيائية:
                    1. المساحة المتقابلة للصفيحتين (A): تتناسب سعة المتسعة طردياً مع المساحة المتقابلة (C ∝ A).
                    2. البعد بين الصفيحتين (d): تتناسب سعة المتسعة عكسياً مع البعد بينهما (C ∝ 1/d).
                    3. نوع الوسط العازل بين الصفيحتين: إدخال مادة عازلة ثابت عزلها k يزيد السعة بمقدار k مرة.
                    
                    العلاقة الرياضية الجامعة:
                    C = ε₀ · (A / d)  (في الفراغ أو الهواء)
                    Ck = k · ε₀ · (A / d)  (بوجود مادة عازلة)
                    حيث ε₀ هي سماحية الفراغ وتساوي 8.85x10^-12 C²/(N·m²).
                """.trimIndent(),
                orderIndex = 3,
                estimatedMinutes = 25,
                keyFormulas = "C = ε₀ · A / d  |  E = ΔV / d",
                ministerialNotes = "تنبيه وزاري: عند تحويل الوحدات، المساحة cm² تُضرب في 10^-4 لتصبح m²، والبعد mm يُضرب في 10^-3 ليصبح m."
            ),
            TopicEntity(
                id = "top_1_4",
                chapterId = "ch_1",
                title = "ربط المتسعات على التوازي والتوالي والطاقة المختزنة",
                summary = "قوانين السعة المكافئة لربط التوازي والتوالي، والطاقة الكامنة الكهربائية المختزنة PEelectric.",
                content = """
                    أولاً: ربط التوازي:
                    - الغرض منه: زيادة السعة المكافئة لتخزين شحنة كهربائية أكبر عند ثبوت فرق الجهد.
                    - فرق الجهد متساوٍ: ΔVtotal = ΔV1 = ΔV2 = ΔV3
                    - الشحنة الكلية: Qtotal = Q1 + Q2 + Q3
                    - السعة المكافئة: Ceq = C1 + C2 + C3
                    
                    ثانياً: ربط التوالي:
                    - الغرض منه: وضع فرق جهد كهربائي كبير على طرفي المجموعة قد لا تتحمله أي متسعة منفردة.
                    - الشحنة متساوية: Qtotal = Q1 = Q2 = Q3
                    - فرق الجهد الكلي: ΔVtotal = ΔV1 + ΔV2 + ΔV3
                    - مقلوب السعة المكافئة: 1/Ceq = 1/C1 + 1/C2 + 1/C3
                    
                    الطاقة المختزنة في المجال الكهربائي للمتسعة:
                    PE = 1/2 · Q · ΔV = 1/2 · C · (ΔV)² = 1/2 · (Q² / C)  (وتُقاس بالجول Joule).
                """.trimIndent(),
                orderIndex = 4,
                estimatedMinutes = 35,
                keyFormulas = "Ceq(توازي) = C1 + C2  |  1/Ceq(توالي) = 1/C1 + 1/C2  |  PE = 1/2 C(ΔV)²",
                ministerialNotes = "في مسائل التوالي والتوازي مع إدخال العازل: ابدأ دائماً بتحديد المتسعة التي دخل عليها العازل، وهل المجموعة لا تزال متصلة بالبطارية أم فُصلت."
            ),
            TopicEntity(
                id = "top_2_1",
                chapterId = "ch_2",
                title = "القوة الدافعة الكهربائية الحركية (motional emf)",
                summary = "توليد قوة دافعة كهربائية حركية على ساق موصلة تتحرك عمودياً داخل مجال مغناطيسي منتظم.",
                content = """
                    عند تحريك ساق موصلة طولها L وبسرعة v عمودياً على فيض مغناطيسي منتظم كثافته B، تتأثر الشحنات الحرة داخل الساق بقوة مغناطيسية Fb1 = q(v x B).
                    تعمل هذه القوة على فصل الشحنات الموجبة نحو أحد طرفي الساق والشحنات السالبة نحو الطرف الآخر، فيتولد فرق جهد كهربائي يُسمى القوة الدافعة الكهربائية الحركية (motional emf):
                    εmotional = v · B · L · sin(θ)
                    
                    وإذا كانت الساق جزءاً من دائرة مقفلة (سكة موصلة مع مصباح ومقاومة R):
                    - التيار المحتث: Iind = εmotional / R = (v · B · L) / R
                    - القوة المعرقلة (الساحبة): Fpull = Iind · L · B = (v · B² · L²) / R
                    - القدرة المتبددة: P = Iind² · R = (v² · B² · L²) / R  وهذا يمثل تطبيقاً لقانون حفظ الطاقة.
                """.trimIndent(),
                orderIndex = 1,
                estimatedMinutes = 25,
                keyFormulas = "εmotional = v·B·L  |  Iind = εmotional / R  |  P = Iind²·R",
                ministerialNotes = "سؤال وزاري شهير: علل: يُعد تولد القوة الدافعة الحركية تطبيقاً لقانون حفظ الطاقة؟"
            )
        )
        dao.insertTopics(topics)

        // 4. Study Files
        val files = listOf(
            StudyFileEntity(
                id = "file_1",
                chapterId = "ch_1",
                topicId = "top_1_1",
                title = "ملزمة وزاريات الفصل الأول الشاملة (المتسعات) - الأستاذ أحمد الدهاجي",
                description = "تحتوي على كافة الأسئلة الكلامية والتعاليل والمسائل الرياضية للامتحانات الوزارية من 2013 إلى 2026 مع الحل النموذجي للأستاذ أحمد الدهاجي.",
                fileType = "PDF",
                fileSize = "6.2 MB",
                downloadCount = 1420,
                viewCount = 3850,
                pdfPreviewContent = "[منصة الأستاذ أحمد الدهاجي - فيزياء السادس الإعدادي]\nالملزمة النموذجية لوزاريات الفصل الأول (المتسعات)"
            ),
            StudyFileEntity(
                id = "file_2",
                chapterId = "ch_1",
                topicId = "top_1_4",
                title = "مخطط القوانين والملاحظات الذهبية لمسائل التوالي والتوازي والعوازل",
                description = "ورقة ذهبية ملخصة تتضمن مفاتيح حل أصعب المسائل الوزارية عندما تكون المجموعة متصلة أو مفصولة.",
                fileType = "MINISTERIAL",
                fileSize = "2.1 MB",
                downloadCount = 2150,
                viewCount = 5400,
                pdfPreviewContent = "[الأستاذ أحمد الدهاجي - الكبسولة الوزارية]\nخارطة طريق حل مسائل المتسعات"
            )
        )
        dao.insertStudyFiles(files)

        // 5. Announcements
        val announcements = listOf(
            AnnouncementEntity(
                id = "ann_1",
                title = "مرحباً بكم في منصة الأستاذ أحمد الدهاجي لفيزياء السادس الإعدادي",
                content = "أعزائي طلبة السادس العلمي في عراقنا الحبيب، تم إطلاق المنصة الرسمية بحلتها الجديدة لتكون دليلك ورفيقك نحو الدرجة الكاملة (100) في الامتحان الوزاري بإذن الله.",
                author = "الأستاذ أحمد الدهاجي",
                priority = "HIGH",
                date = "2026-10-14"
            )
        )
        dao.insertAnnouncements(announcements)

        // 6. Notifications for student
        val notifications = listOf(
            NotificationEntity(
                id = "notif_1",
                userId = "student_ali",
                title = "أهلاً بك يا علي في منصة الفيزياء",
                message = "ابدأ الآن بدراسة موضوعات الفصل الأول (المتسعات) وتتبع تقدمك نحو الـ 100 الوزارية.",
                type = "WELCOME"
            )
        )
        dao.insertNotification(notifications[0])

        // 7. Initial Progress
        dao.insertProgress(
            StudentProgressEntity(
                id = "prog_1",
                userId = "student_ali",
                topicId = "top_1_1",
                isCompleted = true,
                score = 100
            )
        )

        // 8. Daily Exams (Part 2 & 3: Daily Quizzes with photo submission)
        val dailyExam = DailyExamEntity(
            id = "daily_1",
            title = "الامتحان اليومي رقم (1): المتسعات وإدخال العازل",
            description = "امتحان يومي مؤقت مدته 60 دقيقة. حل المسألة في ورقة بخط واضح وارفع صور الحل المكون من 1 إلى 10 صور.",
            chapterId = "ch_1",
            durationMinutes = 60,
            totalMarks = 100,
            instructions = "1. اكتب اسمك وتاريخ اليوم في أعلى الورقة.\n2. التقط صوراً عمودية وواضحة للحل.\n3. تأكد من إرسال الإجابة قبل انتهاء العد التنازلي.",
            questionImagesJson = "[\"سؤال الامتحان: متسعتان (C1=4μF, C2=8μF) مربوطتان على التوازي، شُحنت المجموعة بشحنة كلية (Qtotal=600μC). أُدخل لوح عازل كهربائياً ثابت عزلها k بين صفيحتي المتسعة الأولى والمجموعة ما زالت متصلة بالمصدر، فازدادت شحنة المجموعة بمقدار 240μC. احسب: 1. ثابت العزل k. 2. شحنة كل متسعة بعد إدخال العازل.\"]",
            startTime = System.currentTimeMillis() - 1800000L, // Started 30 mins ago
            endTime = System.currentTimeMillis() + 86400000L, // Valid for 24h
            status = "ACTIVE"
        )
        dao.insertDailyExam(dailyExam)

        // Pre-seed a submission waiting for grading from student Ali
        val submission = DailyExamSubmissionEntity(
            id = "sub_1",
            examId = "daily_1",
            studentId = "student_ali",
            studentName = "علي حيدر الكرخي",
            studentEmail = "student@gmail.com",
            startedAt = System.currentTimeMillis() - 1500000L,
            submittedAt = System.currentTimeMillis() - 900000L,
            imagesJson = "[\"صورة الحل 1 - خطوات حساب فرق الجهد الكلي والشحنة بعد العازل\"]",
            imageCount = 1,
            grade = null,
            maxMarks = 100,
            status = "PENDING_GRADING",
            teacherNotes = ""
        )
        dao.insertSubmission(submission)

        // Pre-seed a graded submission from student Fatima
        val gradedSubmission = DailyExamSubmissionEntity(
            id = "sub_2",
            examId = "daily_1",
            studentId = "student_fatima",
            studentName = "فاطمة محمد الزبيدي",
            studentEmail = "fatima.z@gmail.com",
            startedAt = System.currentTimeMillis() - 3600000L,
            submittedAt = System.currentTimeMillis() - 2500000L,
            imagesJson = "[\"صورة الحل - إجابة نموذجية كاملة\"]",
            imageCount = 1,
            grade = 98,
            maxMarks = 100,
            status = "GRADED",
            teacherNotes = "أحسنتِ يا فاطمة، حل علمي وترتيب نموذجي يستحق الـ 100 في الامتحان الوزاري.",
            gradedBy = "الأستاذ أحمد الدهاجي",
            gradedAt = System.currentTimeMillis() - 1800000L
        )
        dao.insertSubmission(gradedSubmission)

        // 9. Teacher Support Inquiry
        val supportThread = TeacherSupportThreadEntity(
            id = "thread_1",
            studentId = "student_ali",
            studentName = "علي حيدر الكرخي",
            title = "استفسار بخصوص مسائل العازل المجهول في ربط التوازي",
            category = "سؤال علمي",
            status = "NEW",
            createdAt = System.currentTimeMillis() - 7200000L,
            updatedAt = System.currentTimeMillis() - 7200000L
        )
        dao.insertSupportThread(supportThread)

        dao.insertSupportMessage(
            TeacherSupportMessageEntity(
                id = "msg_1",
                threadId = "thread_1",
                senderId = "student_ali",
                senderName = "علي حيدر الكرخي",
                senderRole = "student",
                content = "أستاذنا الفاضل، متى نستخدم العبارة 'ما زالت متصلة' في حساب فرق الجهد قبل وبعد العازل؟ شكراً لكم.",
                createdAt = System.currentTimeMillis() - 7200000L
            )
        )

        // 10. Initial Platform Settings
        val initialSettings = listOf(
            AppSettingEntity("platform_name", "منصة الأستاذ أحمد الدهاجي"),
            AppSettingEntity("physics_subject", "فيزياء السادس الإعدادي (العلمي)"),
            AppSettingEntity("contact_phone", "+964 770 123 4567"),
            AppSettingEntity("contact_location", "بغداد - العراق"),
            AppSettingEntity("ministerial_exam_date", "2026-06-15"),
            AppSettingEntity("max_exam_images", "10"),
            AppSettingEntity("default_exam_duration", "60")
        )
        dao.insertSettings(initialSettings)

        // 11. Initial Audit Log
        dao.insertAuditLog(
            AuditLogEntity(
                id = "log_init",
                adminId = "admin_dahaji",
                adminName = "الأستاذ أحمد الدهاجي",
                actionType = "CREATE_CONTENT",
                entityName = "system",
                entityId = "init",
                details = "تمت تهيئة بيانات المنصة الرسمية وتفعيل لوحة الإدارة وقاعدة البيانات بنجاح.",
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
