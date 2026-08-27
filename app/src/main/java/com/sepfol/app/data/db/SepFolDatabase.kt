package com.sepfol.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sepfol.app.data.dao.BadgeDao
import com.sepfol.app.data.dao.FlashcardDao
import com.sepfol.app.data.dao.PdfDao
import com.sepfol.app.data.dao.VaultDao
import com.sepfol.app.data.entity.CustomBadgeEntity
import com.sepfol.app.data.entity.FlashCardEntity
import com.sepfol.app.data.entity.FlashDeckEntity
import com.sepfol.app.data.entity.PdfHighlightEntity
import com.sepfol.app.data.entity.PdfPageNoteEntity
import com.sepfol.app.data.entity.VaultItemEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        VaultItemEntity::class,
        FlashDeckEntity::class,
        FlashCardEntity::class,
        CustomBadgeEntity::class,
        PdfHighlightEntity::class,
        PdfPageNoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SepFolDatabase : RoomDatabase() {

    abstract fun vaultDao(): VaultDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun badgeDao(): BadgeDao
    abstract fun pdfDao(): PdfDao

    companion object {
        @Volatile
        private var INSTANCE: SepFolDatabase? = null

        fun getInstance(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)): SepFolDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SepFolDatabase::class.java,
                    "sepfol_os.db"
                )
                    .addCallback(DatabaseSeederCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseSeederCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    seedDatabase(database)
                }
            }
        }

        private suspend fun seedDatabase(database: SepFolDatabase) {
            val badgeDao = database.badgeDao()
            val vaultDao = database.vaultDao()
            val flashcardDao = database.flashcardDao()

            // 1. Seed Preset Badges
            val badges = listOf(
                CustomBadgeEntity(
                    id = "badge_important",
                    name = "Important",
                    colorHex = "#EF4444",
                    bgTint = "#26EF4444"
                ),
                CustomBadgeEntity(
                    id = "badge_exam",
                    name = "Exam 2026",
                    colorHex = "#8B5CF6",
                    bgTint = "#268B5CF6"
                ),
                CustomBadgeEntity(
                    id = "badge_draft",
                    name = "Draft",
                    colorHex = "#F59E0B",
                    bgTint = "#26F59E0B"
                ),
                CustomBadgeEntity(
                    id = "badge_review",
                    name = "Review",
                    colorHex = "#06B6D4",
                    bgTint = "#2606B6D4"
                ),
                CustomBadgeEntity(
                    id = "badge_core",
                    name = "Core Concepts",
                    colorHex = "#10B981",
                    bgTint = "#2610B981"
                )
            )
            badgeDao.insertBadges(badges)

            // 2. Seed Initial Vault Folders & Files
            val rootFolders = listOf(
                VaultItemEntity(
                    id = "folder_cs",
                    name = "Computer Systems",
                    isDirectory = true,
                    parentId = null,
                    sizeBytes = 0L,
                    tags = listOf("#CS", "#Architecture"),
                    badgeId = "badge_core"
                ),
                VaultItemEntity(
                    id = "folder_med",
                    name = "Biomedical Sciences",
                    isDirectory = true,
                    parentId = null,
                    sizeBytes = 0L,
                    tags = listOf("#Medicine", "#Anatomy"),
                    badgeId = "badge_important"
                ),
                VaultItemEntity(
                    id = "file_welcome",
                    name = "SepFol_Quickstart.md",
                    isDirectory = false,
                    parentId = null,
                    sizeBytes = 1420L,
                    mimeType = "text/markdown",
                    extension = "md",
                    tags = listOf("#Guide", "#Overview"),
                    badgeId = "badge_review",
                    contentData = """
                        # Welcome to SepFol OS
                        **SepFol** is an offline-first high-performance workspace combining a local document vault and an active-recall flashcard engine.

                        ### Key Capabilities:
                        - 🗄️ **Local Document Vault**: Organize hierarchical files & markdown notes with smart tagging.
                        - ⚡ **Spaced Repetition Engine**: Flip through active recall decks with customizable theme palettes.
                        - 🏷️ **Smart Tag Analytics**: Automatic tag color hashing and multidimensional grouping.
                        - 💎 **Liquid Glass UI**: Material Design 3 cyber aesthetics with custom frosted blur shaders.
                    """.trimIndent()
                )
            )
            vaultDao.insertItems(rootFolders)

            val childFiles = listOf(
                VaultItemEntity(
                    id = "file_cs_arch",
                    name = "Pipelining_Hazards.md",
                    isDirectory = false,
                    parentId = "folder_cs",
                    sizeBytes = 2850L,
                    mimeType = "text/markdown",
                    extension = "md",
                    tags = listOf("#Hardware", "#Architecture", "#HighYield"),
                    badgeId = "badge_exam",
                    contentData = """
                        # CPU Pipelining & Hazard Resolution

                        ## 1. Structural Hazards
                        Occur when multiple instructions compete for the same hardware resource concurrently (e.g., single memory port for Instruction Fetch and Data Access).
                        - **Resolution**: Duplicate hardware (separate I-Cache and D-Cache) or insert bubble stalls.

                        ## 2. Data Hazards
                        Data dependency conflicts:
                        - **RAW (Read After Write)**: True dependency. Fixed via data forwarding/bypassing.
                        - **WAR (Write After Read)**: Anti-dependency.
                        - **WAW (Write After Write)**: Output dependency.

                        ## 3. Control Hazards
                        Branch instructions alter program counter unpredictably.
                        - **Mitigation**: Dynamic branch prediction (2-bit saturating counters, tournament predictors) and branch target buffers (BTB).
                    """.trimIndent()
                ),
                VaultItemEntity(
                    id = "file_med_cardio",
                    name = "Cardiovascular_Pathology.md",
                    isDirectory = false,
                    parentId = "folder_med",
                    sizeBytes = 3120L,
                    mimeType = "text/markdown",
                    extension = "md",
                    tags = listOf("#Cardio", "#Pathology", "#BoardPrep"),
                    badgeId = "badge_important",
                    contentData = """
                        # Cardiovascular Pathology & Electrophysiology

                        ## Sinoatrial (SA) Node Electrophysiology
                        - Action Potential Phase 4 (Pacemaker Potential): Driven by **I_f (funny current)** sodium influx and decreasing potassium permeability.
                        - Phase 0: Depolarization mediated by **L-type Ca2+ channels**, NOT rapid Na+ channels.
                        - Phase 3: Repolarization driven by K+ efflux.

                        ## Myocardial Infarction Biomarkers
                        - **Cardiac Troponin I/T**: Highest sensitivity and specificity. Rises 2-4 hrs, peaks 24 hrs, persists 7-10 days.
                        - **CK-MB**: Useful for diagnosing early reinfarction (normalizes within 48-72 hrs).
                    """.trimIndent()
                )
            )
            vaultDao.insertItems(childFiles)

            // 3. Seed Initial Flash Decks & Cards
            val deck1 = FlashDeckEntity(
                id = "deck_csa",
                name = "Computer Systems Architecture",
                paletteIndex = 3,
                createdAt = System.currentTimeMillis() - 86400000L
            )
            val deck2 = FlashDeckEntity(
                id = "deck_anat",
                name = "Anatomy & Physiology Recall",
                paletteIndex = 0,
                createdAt = System.currentTimeMillis() - 43200000L
            )
            flashcardDao.insertDecks(listOf(deck1, deck2))

            val cards = listOf(
                FlashCardEntity(
                    id = "card_csa_1",
                    deckId = "deck_csa",
                    question = "What are the three primary categories of pipeline hazards in modern superscalar processors?",
                    answer = "1. Structural Hazards (hardware resource conflict)\n2. Data Hazards (RAW, WAR, WAW dependencies)\n3. Control Hazards (branch penalties & instruction redirect)",
                    isMastered = false,
                    tags = listOf("#Hardware", "#Architecture")
                ),
                FlashCardEntity(
                    id = "card_csa_2",
                    deckId = "deck_csa",
                    question = "Explain the difference between Write-Through and Write-Back cache write policies.",
                    answer = "Write-Through updates both cache line and main memory simultaneously on every write (higher bus bandwidth). Write-Back only updates the cache line and marks a 'dirty' bit, deferring main memory write until the block is evicted.",
                    isMastered = true,
                    tags = listOf("#Memory", "#Cache", "#HighYield")
                ),
                FlashCardEntity(
                    id = "card_csa_3",
                    deckId = "deck_csa",
                    question = "State Amdahl's Law formula and its architectural implication.",
                    answer = "Speedup = 1 / ((1 - P) + (P / S))\nWhere P = parallel fraction, S = speedup of parallel portion.\nIt proves that the non-parallel serial bottleneck strictly bounds total achievable speedup regardless of core count.",
                    isMastered = false,
                    tags = listOf("#Formulas", "#Performance")
                ),
                FlashCardEntity(
                    id = "card_anat_1",
                    deckId = "deck_anat",
                    question = "Which specialized cardiac tissue serves as the primary intrinsic pacemaker of the heart?",
                    answer = "The Sinoatrial (SA) Node, located in the subepicardial region of the superior posterolateral right atrium.",
                    isMastered = false,
                    tags = listOf("#Cardio", "#Anatomy")
                ),
                FlashCardEntity(
                    id = "card_anat_2",
                    deckId = "deck_anat",
                    question = "Which Cranial Nerve delivers parasympathetic visceral motor control to thoracic and abdominal organs?",
                    answer = "Cranial Nerve X (Vagus Nerve), providing parasympathetic preganglionic innervation down to the splenic flexure of the colon.",
                    isMastered = false,
                    tags = listOf("#Neuro", "#HighYield")
                ),
                FlashCardEntity(
                    id = "card_anat_3",
                    deckId = "deck_anat",
                    question = "Differentiate between Type I and Type II alveolar pneumocytes in human lungs.",
                    answer = "Type I Pneumocytes: Thin, squamous cells covering ~95% of alveolar surface area dedicated to passive gas exchange.\nType II Pneumocytes: Cuboidal cells that synthesize dipalmitoylphosphatidylcholine (pulmonary surfactant) and serve as stem cells to regenerate Type I cells.",
                    isMastered = true,
                    tags = listOf("#Pulmonary", "#Histology")
                )
            )
            flashcardDao.insertCards(cards)
        }
    }
}
