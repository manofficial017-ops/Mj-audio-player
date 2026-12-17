package com.example.data.local

object CatalogSeed {
    const val IMPORTED_ALBUM_ID = "album_imported_local"

    val albums: List<AlbumEntity> = listOf(
        AlbumEntity(
            id = "album_j5_classics",
            title = "Jackson 5 & Early Solo",
            arabicSubtitle = "البدايات الكلاسيكية • 1969–1975",
            releaseYear = 1972,
            eraTag = "Motown Era",
            descriptionAr = "انطلاقة مايكل جاكسون الأسطورية مع فرقة جاكسون 5 وبداياته الفردية في عصر موتاون.",
            accentColorHex = 0xFFE68A3E
        ),
        AlbumEntity(
            id = "album_off_the_wall",
            title = "Off the Wall",
            arabicSubtitle = "أوف ذا وول • 1979",
            releaseYear = 1979,
            eraTag = "Disco & Funk",
            descriptionAr = "أول تعاون أسطوري مع المنتج كوينسي جونز والذي أعاد تعريف موسيقى البوب والديسكو والسول.",
            accentColorHex = 0xFFF4B942
        ),
        AlbumEntity(
            id = "album_thriller",
            title = "Thriller",
            arabicSubtitle = "ثريلر • 1982",
            releaseYear = 1982,
            eraTag = "King of Pop",
            descriptionAr = "الألبوم الأكثر مبيعاً في تاريخ الموسيقى، يضم Billie Jean وBeat It وThriller.",
            accentColorHex = 0xFFE04F5F
        ),
        AlbumEntity(
            id = "album_bad",
            title = "Bad",
            arabicSubtitle = "باد • 1987",
            releaseYear = 1987,
            eraTag = "World Tour Era",
            descriptionAr = "ألبوم جريء بصوت إلكتروني قوي وحقق 5 أغانٍ متتالية في المركز الأول.",
            accentColorHex = 0xFFB8B2C8
        ),
        AlbumEntity(
            id = "album_dangerous",
            title = "Dangerous",
            arabicSubtitle = "دينجرس • 1991",
            releaseYear = 1991,
            eraTag = "New Jack Swing",
            descriptionAr = "تحول موسيقي نحو إيقاعات New Jack Swing مع أغاني إنسانية وراقصة خالدة.",
            accentColorHex = 0xFFD99B26
        ),
        AlbumEntity(
            id = "album_history",
            title = "HIStory",
            arabicSubtitle = "هيستوري • 1995",
            releaseYear = 1995,
            eraTag = "HIStory Era",
            descriptionAr = "ألبوم شخصي وملحمي يمزج الروك والأوركسترا والهيب هوب برسائل اجتماعية عميقة.",
            accentColorHex = 0xFFC8A951
        ),
        AlbumEntity(
            id = "album_botdf",
            title = "Blood on the Dance Floor",
            arabicSubtitle = "بلاد أون ذا دانس فلور • 1997",
            releaseYear = 1997,
            eraTag = "Remix & Dark Pop",
            descriptionAr = "مجموعة أغاني إلكترونية داكنة وريمكسات حماسية من حقبة التسعينيات.",
            accentColorHex = 0xFFD13B47
        ),
        AlbumEntity(
            id = "album_invincible",
            title = "Invincible",
            arabicSubtitle = "إنفنسيبل • 2001",
            releaseYear = 2001,
            eraTag = "2000s R&B",
            descriptionAr = "آخر ألبوم استوديو في حياة مايكل جاكسون بإنتاج حديث متطور وصوت R&B ناعم.",
            accentColorHex = 0xFF8C7DF7
        ),
        AlbumEntity(
            id = "album_michael",
            title = "Michael",
            arabicSubtitle = "مايكل • 2010",
            releaseYear = 2010,
            eraTag = "Posthumous",
            descriptionAr = "أعمال مختارة صدرت بعد رحيله تبرز دفء صوته وتعاوناته الفنية.",
            accentColorHex = 0xFF6B8CE8
        ),
        AlbumEntity(
            id = "album_xscape",
            title = "Xscape",
            arabicSubtitle = "إكس سكيب • 2014",
            releaseYear = 2014,
            eraTag = "Vault Sessions",
            descriptionAr = "تسجيلات أرشيفية نادرة أُعيد توزيعها بأسلوب عصري يحافظ على روح مايكل الأصلية.",
            accentColorHex = 0xFF4ECDC4
        )
    )

    val songs: List<SongEntity> = buildList {
        fun addAlbumSongs(
            albumId: String,
            year: Int,
            tracks: List<Triple<String, Long, String>>
        ) {
            tracks.forEachIndexed { idx, (title, durationMs, trivia) ->
                val slug = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                add(
                    SongEntity(
                        id = "${albumId}_$slug",
                        albumId = albumId,
                        title = title,
                        artist = if (albumId == "album_j5_classics" && idx < 4) "The Jackson 5" else "Michael Jackson",
                        trackNumber = idx + 1,
                        durationMs = durationMs,
                        releaseYear = year,
                        triviaAr = trivia
                    )
                )
            }
        }

        addAlbumSongs(
            "album_j5_classics", 1972, listOf(
                Triple("I Want You Back", 178_000L, "أول أغنية لفرقة جاكسون 5 تتصدر قائمة بيلبورد عام 1969."),
                Triple("ABC", 177_000L, "إيقاع مبهج وبسيط رسّخ نجومية مايكل الطفل عالمياً."),
                Triple("The Love You Save", 181_000L, "من كلاسيكيات موتاون التي أظهرت طاقة مايكل الصوتية المبكرة."),
                Triple("I'll Be There", 237_000L, "أغنية بالاد مؤثرة أصبحت من أكثر أغاني الفرقة خلوداً."),
                Triple("Got to Be There", 203_000L, "أول أغنية فردية رسمية لمايكل جاكسون عام 1971."),
                Triple("Rockin' Robin", 152_000L, "أغنية إيقاعية خفيفة حققت نجاحاً ضخماً في بداياته الفردية."),
                Triple("Ben", 164_000L, "حصدت جائزة غولدن غلوب وترشحت للأوسكار كأفضل أغنية فيلم.")
            )
        )

        addAlbumSongs(
            "album_off_the_wall", 1979, listOf(
                Triple("Don't Stop 'Til You Get Enough", 365_000L, "أول أغنية كتبها ولحنها مايكل بنفسه وتوجت بجائزة غرامي."),
                Triple("Rock with You", 220_000L, "جوهرة ديسكو ناعمة وأحد أشهر ألحان رود تيمبرتون."),
                Triple("Workin' Day and Night", 314_000L, "أداء صوتي سريع وطاقة إيقاعية أصبحت فقرة أساسية في حفلاته."),
                Triple("Get on the Floor", 279_000L, "يمزج الفانك بخطوط الباس الحيوية وتوزيع كوينسي جونز."),
                Triple("Off the Wall", 246_000L, "الأغنية التي حملت اسم الألبوم وتحتفي بالتفاؤل والموسيقى."),
                Triple("Girlfriend", 185_000L, "كتبها بول مكارتني خصيصاً لصوت مايكل جاكسون."),
                Triple("She's Out of My Life", 218_000L, "بالاد درامية غناها مايكل بإحساس صادق أبكاه في الاستوديو."),
                Triple("I Can't Help It", 268_000L, "تعاون رائع مع ستيفي وندر في اللحن والتوزيع."),
                Triple("It's the Falling in Love", 228_000L, "دويتو ناعم يجمع البوب والسول بأسلوب أواخر السبعينيات."),
                Triple("Burn This Disco Out", 220_000L, "ختام راقص متواصل يبرز إيقاعات الديسكو اللامعة.")
            )
        )

        addAlbumSongs(
            "album_thriller", 1982, listOf(
                Triple("Wanna Be Startin' Somethin'", 363_000L, "افتتاحية نارية لألبوم Thriller وظلت افتتاحية لمعظم جولاته العالمية."),
                Triple("Baby Be Mine", 260_000L, "مزيج سينث-بوب دافئ من كتابة رود تيمبرتون."),
                Triple("The Girl Is Mine", 222_000L, "دويتو شهير يجمع مايكل جاكسون وبول مكارتني."),
                Triple("Thriller", 357_000L, "العمل السينمائي الأشهر في تاريخ الفيديوكليب مع سرد فنسنت برايس."),
                Triple("Beat It", 258_000L, "تمزج الروك بالبوب مع عزف جيتار أسطوري لإيدي فان هالين."),
                Triple("Billie Jean", 294_000L, "الأغنية التي قدّم فيها مايكل رقصة Moonwalk لأول مرة عام 1983."),
                Triple("Human Nature", 246_000L, "توزيع هادئ ساحر أبدعه أعضاء فرقة Toto."),
                Triple("P.Y.T. (Pretty Young Thing)", 239_000L, "إيقاع فانك مفعم بالحيوية وبصمة صوتية لا تُنسى."),
                Triple("The Lady in My Life", 299_000L, "ختام رومانسي دافئ يظهر نعومة طبقات مايكل الصوتية.")
            )
        )

        addAlbumSongs(
            "album_bad", 1987, listOf(
                Triple("Bad", 247_000L, "مواجهة إيقاعية جريئة مع فيديوكليب أخرجه مارتن سكورسيزي."),
                Triple("The Way You Make Me Feel", 298_000L, "إيقاع شافل مميز وبصمة راقصة من أشهر أغانيه."),
                Triple("Speed Demon", 241_000L, "إيقاع سريع مستوحى من قيادة السيارات والمطاردات."),
                Triple("Liberian Girl", 233_000L, "أغنية حالمة تبدأ بعبارات سواحيلية ساحرة وتوزيع ناعم."),
                Triple("Just Good Friends", 246_000L, "دويتو حيوي يجمع مايكل جاكسون مع ستيفي وندر."),
                Triple("Another Part of Me", 234_000L, "رسالة وحدة كونية قُدمت في فيلم Captain EO وجولة Bad."),
                Triple("Man in the Mirror", 319_000L, "نشيد التغيير الذاتي مع جوقة غوسبل مهيبة في الذروة."),
                Triple("I Just Can't Stop Loving You", 253_000L, "بالاد رومانسية تصدرت القوائم قبل طرح الألبوم."),
                Triple("Dirty Diana", 281_000L, "روك درامي قوي بمشاركة عازف الجيتار ستيف ستيفنز."),
                Triple("Smooth Criminal", 257_000L, "تضم خط الباس الأشهر والميلان الأسطوري بزاوية 45 درجة."),
                Triple("Leave Me Alone", 280_000L, "رد موسيقي ساخر على ملاحقات الصحافة والشائعات.")
            )
        )

        addAlbumSongs(
            "album_dangerous", 1991, listOf(
                Triple("Jam", 339_000L, "افتتاحية جولة Dangerous بمشاركة مايكل جوردان في الكليب."),
                Triple("Why You Wanna Trip on Me", 324_000L, "إيقاع صناعي حاد يناقش القضايا الاجتماعية."),
                Triple("In the Closet", 391_000L, "إيقاع راقص أنيق بتوزيع تيدي رايلي."),
                Triple("She Drives Me Wild", 221_000L, "توظيف إبداعي لأصوات السيارات كإيقاع موسيقي."),
                Triple("Remember the Time", 240_000L, "تحفة New Jack Swing بكليب فرعوني شهير."),
                Triple("Can't Let Her Get Away", 298_000L, "تجربة إيقاعية متقدمة تعتمد على تعدد طبقات البيت."),
                Triple("Heal the World", 385_000L, "رسالة سلام عالمية أطلق مايكل باسمها مؤسسته الخيرية."),
                Triple("Black or White", 255_000L, "مزيج روك وبوب عالمي يدعو لنبذ العنصرية."),
                Triple("Who Is It", 394_000L, "تحفة غامضة بنغمات بيت بوكس ارتجلها مايكل بنفسه."),
                Triple("Give In to Me", 328_000L, "أغنية هارد روك بمشاركة عازف الجيتار سلاش."),
                Triple("Will You Be There", 460_000L, "تبدأ بأوركسترا بيتهوفن وتتحول لدعاء إنساني مؤثر."),
                Triple("Keep the Faith", 357_000L, "رسالة أمل وإصرار بمرافقة جوقة غوسبل."),
                Triple("Gone Too Soon", 202_000L, "رثاء رقيق ومؤثر لرايان وايت."),
                Triple("Dangerous", 419_000L, "الأغنية التي اشتهرت بأدائها المسرحي المتقن بالقبعة والبدلة.")
            )
        )

        addAlbumSongs(
            "album_history", 1995, listOf(
                Triple("Scream", 278_000L, "دويتو ثوري مع جانيت جاكسون وصاحب أحد أضخم الفيديوكليبات."),
                Triple("They Don't Care About Us", 284_000L, "نشيد احتجاجي بإيقاعات قرع طبول حماسية في البرازيل."),
                Triple("Stranger in Moscow", 344_000L, "كتبها مايكل في موسكو بأجواء مطرية حزينة وإيقاع بيت بوكس دقيق."),
                Triple("This Time Around", 260_000L, "تعاون مع ذا نوتوريوس بي.آي.جي بنبرة قوية."),
                Triple("Earth Song", 406_000L, "ملحمة بيئية وإنسانية تصدرت قوائم العالم بصوت أوبرالي مذهل."),
                Triple("D.S.", 289_000L, "روك غاضب بمشاركة سلاش على الجيتار."),
                Triple("Money", 281_000L, "نقد حاد للجشع بأسلوب إيقاعي ساخر."),
                Triple("Come Together", 242_000L, "إعادة تقديم حماسية لأغنية البيتلز الكلاسيكية."),
                Triple("You Are Not Alone", 345_000L, "أول أغنية في التاريخ تدخل قائمة Billboard Hot 100 مباشرة بالمركز الأول."),
                Triple("Childhood", 268_000L, "تأمل أوركسترالي صادق في طفولته التي لم يعشها."),
                Triple("Tabloid Junkie", 272_000L, "إيقاع مركب يواجه صحافة الإثارة."),
                Triple("2 Bad", 289_000L, "استعراض راقص صاخب ظهر لاحقاً في فيلم Ghosts."),
                Triple("HIStory", 397_000L, "رحلة صوتية عبر التاريخ مع مقتطفات خطابات عالمية."),
                Triple("Little Susie", 373_000L, "قطعة درامية قوطية بأسلوب كلاسيكي."),
                Triple("Smile", 296_000L, "إعادة أداء لأغنية تشارلي تشابلن المفضلة لدى مايكل.")
            )
        )

        addAlbumSongs(
            "album_botdf", 1997, listOf(
                Triple("Blood on the Dance Floor", 251_000L, "أغنية إلكترونية إيقاعية متسارعة تصدرت القوائم البريطانية."),
                Triple("Morphine", 388_000L, "تتبدل بين روك صاخب ومقطع هادئ حزين في المنتصف."),
                Triple("Superfly Sister", 387_000L, "فانك ثقيل بتأثيرات إلكترونية تجريبية."),
                Triple("Ghosts", 313_000L, "عمل استعراضي مرعب أبدع فيه مايكل في الفيلم القصير Ghosts."),
                Triple("Is It Scary", 335_000L, "مزيج درامي من الأوركسترا والإيقاعات الحادة.")
            )
        )

        addAlbumSongs(
            "album_invincible", 2001, listOf(
                Triple("Unbreakable", 386_000L, "افتتاحية قوية بإنتاج رودني جيركينز."),
                Triple("Heartbreaker", 309_000L, "توظيف مبكر لتأثيرات الدابستيب والساينث."),
                Triple("Invincible", 286_000L, "أغنية العنوان بإيقاع R&B محكم."),
                Triple("Break of Dawn", 333_000L, "أغنية رومانسية حالمة كانت من المفضلات لدى مايكل."),
                Triple("Heaven Can Wait", 289_000L, "نغمة سول دافئة بأداء صوتي عاطفي."),
                Triple("You Rock My World", 339_000L, "أشهر أغاني الألبوم بإيقاع ديسكو عصري وكليب سينمائي."),
                Triple("Butterflies", 280_000L, "بالاد ناعمة أظهرت مرونة صوت مايكل في طبقاته العالية."),
                Triple("Speechless", 198_000L, "كتبها مايكل بالكامل بنفسه تعبيراً عن البراءة والدهشة."),
                Triple("2000 Watts", 264_000L, "يغني فيها مايكل بطبقة صوتية عميقة غير معتادة."),
                Triple("You Are My Life", 273_000L, "أهداها مايكل لأطفاله بمشاعر أبوية صادقة."),
                Triple("Privacy", 305_000L, "صرخة غاضبة ضد انتهاك الخصوصية بمشاركة سلاش."),
                Triple("Don't Walk Away", 264_000L, "بالاد كلاسيكية حزينة على البيانو."),
                Triple("Cry", 300_000L, "دعوة للسلام والتكاتف في بدايات الألفية."),
                Triple("The Lost Children", 240_000L, "تحية للأطفال المهمشين حول العالم."),
                Triple("Whatever Happens", 296_000L, "تعاون لاتيني مميز مع عازف الجيتار كارلوس سانتانا."),
                Triple("Threatened", 258_000L, "ختام سينمائي مستوحى من أسلوب Twilight Zone.")
            )
        )

        addAlbumSongs(
            "album_michael", 2010, listOf(
                Triple("Hold My Hand", 212_000L, "دويتو إنساني دافئ مع أيكون."),
                Triple("Hollywood Tonight", 270_000L, "إيقاع راقص يحكي طموح فتاة في هوليوود."),
                Triple("Keep Your Head Up", 289_000L, "أغنية تحفيزية تدعو للتفاؤل والصمود."),
                Triple("(I Like) The Way You Love Me", 273_000L, "تبرز عملية تسجيل مايكل الأولية بصوته الدافئ."),
                Triple("Best of Joy", 182_000L, "من آخر الأغاني التي سجلها مايكل عام 2009."),
                Triple("Behind the Mask", 301_000L, "إعادة توزيع لأغنية فرقة YMO بروح الثمانينيات.")
            )
        )

        addAlbumSongs(
            "album_xscape", 2014, listOf(
                Triple("Love Never Felt So Good", 234_000L, "كتبت عام 1983 وتصدرت القوائم بنسخة ديسكو معاصرة."),
                Triple("Chicago", 245_000L, "إيقاع متوازن يروي قصة عاطفية درامية."),
                Triple("Loving You", 195_000L, "أغنية عذبة سُجلت خلال جلسات ألبوم Bad."),
                Triple("A Place with No Name", 335_000L, "مستوحاة من أجواء السفر والحرية."),
                Triple("Slave to the Rhythm", 255_000L, "توزيع قوي أُدي بتقنية الهولوغرام في حفل بيلبورد 2014."),
                Triple("Do You Know Where Your Children Are", 276_000L, "رسالة اجتماعية جريئة من جلسات التسعينيات."),
                Triple("Blue Gangsta", 254_000L, "أغنية درامية بإيقاع حاد وصوت أوركسترالي."),
                Triple("Xscape", 244_000L, "أغنية العنوان الحماسية عن الهروب من الضغوط.")
            )
        )
    }
}
