package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import com.example.domain.model.WordVariant
import kotlin.random.Random

object WordPuzzleBank {

    private data class WordEntry(val word: String, val clue: String, val riddle: String)

    // 150 distinct curated English words so every Word Puzzle level 1..150 is 100% unique!
    private val wordList: List<WordEntry> = listOf(
        // Easy (4-5 letters)
        WordEntry("MIND", "Where thoughts and memories live", "I think without moving and dream while you sleep."),
        WordEntry("STAR", "Bright sun shining in the night sky", "I burn in deep space and sparkle at night."),
        WordEntry("CODE", "Instructions written for computers", "Programmers write me to bring apps to life."),
        WordEntry("QUIZ", "Short test of knowledge", "A rapid round of questions to challenge your wits."),
        WordEntry("CLUE", "Helpful piece of evidence", "Detectives collect me to crack a mystery."),
        WordEntry("ECHO", "Sound bouncing back off a canyon", "I speak without a mouth and answer when you shout."),
        WordEntry("TIME", "Measured in seconds and hours", "I fly without wings and never turn backward."),
        WordEntry("GOLD", "Precious yellow metal", "A gleaming prize won by champions."),
        WordEntry("PEAK", "Highest point of a mountain", "Climbers celebrate when they stand upon me."),
        WordEntry("WAVE", "Moving crest across the ocean", "I rise in the sea and greet you on the shore."),
        WordEntry("GEAR", "Toothed wheel inside a clock", "I spin with partners to power machines."),
        WordEntry("GLOW", "Soft steady radiance", "Fireflies carry me through summer nights."),
        WordEntry("MAZE", "Twisting puzzle of paths", "Walk my winding corridors to find the exit."),
        WordEntry("SPARK", "Tiny flash of bright energy", "One bright flash of me can ignite a great idea."),
        WordEntry("BRAIN", "Organ powering human intelligence", "Inside your skull, I run billions of neurons."),
        WordEntry("LOGIC", "Clear structured reasoning", "I turn clues into certainty step by step."),
        WordEntry("FOCUS", "Sharp undivided attention", "Hold me steady to solve tough puzzles."),
        WordEntry("SMART", "Quick-witted and clever", "Describes a thinker who spots patterns fast."),
        WordEntry("THINK", "Use your mind to reason", "Do this before choosing your final answer."),
        WordEntry("SOLVE", "Find the correct answer", "What you do when a mystery clicks into place."),
        WordEntry("QUEST", "Exciting journey for a goal", "Heroes embark on me to earn glory."),
        WordEntry("PRISM", "Glass that splits white light", "Shine sunshine through me to paint a rainbow."),
        WordEntry("ORBIT", "Curved path around a planet", "Satellites trace me smoothly around Earth."),
        WordEntry("COMET", "Icy traveler with a glowing tail", "I streak across the sky every few decades."),
        WordEntry("PULSE", "Rhythmic beat of energy", "You feel me in your wrist when excitement rises."),
        WordEntry("FLAME", "Dancing tongue of fire", "I light a candle and warm a campsite."),
        WordEntry("SHARP", "Keen and quick to notice", "Describes both a blade and a brilliant mind."),
        WordEntry("SKILL", "Ability sharpened through practice", "Training every day makes me stronger."),
        WordEntry("TRICK", "Clever twist or illusion", "A surprising turn hidden inside a riddle."),
        WordEntry("MATCH", "Two things that pair together", "Find my twin in a memory board."),
        // Medium (5-6 letters)
        WordEntry("PUZZLE", "Game that tests ingenuity", "Pieces or clues waiting for you to unite them."),
        WordEntry("MEMORY", "Ability to recall the past", "I hold faces, numbers, and favorite songs."),
        WordEntry("CIPHER", "Secret way of encoding text", "Scramble letters by rule to create me."),
        WordEntry("RIDDLE", "Cleverly phrased word mystery", "I ask a playful question with a hidden answer."),
        WordEntry("GENIUS", "Person of extraordinary intellect", "A master thinker who solves the impossible."),
        WordEntry("NUMBER", "Symbol representing a quantity", "Count me, add me, or arrange me in sequences."),
        WordEntry("VECTOR", "Quantity with size and direction", "I point the way with exact length and angle."),
        WordEntry("PLANET", "Large world orbiting a star", "Earth, Mars, and Jupiter are all examples of me."),
        WordEntry("GALAXY", "Vast island of billions of stars", "The Milky Way is our spinning home of me."),
        WordEntry("NEURON", "Nerve cell transmitting signals", "Millions of me fire whenever you learn something new."),
        WordEntry("SIGNAL", "Message carried as a wave", "I travel through wires or air to share data."),
        WordEntry("BEACON", "Guiding light from afar", "Ships look for my beam along rocky coasts."),
        WordEntry("MIRROR", "Surface that reflects images", "Look at me and I look right back at you."),
        WordEntry("SHADOW", "Dark shape cast by blocking light", "I follow you in sunlight and vanish in pitch dark."),
        WordEntry("COMPASS", "Tool that always points North", "Explorers trust my magnetized needle."),
        WordEntry("BRIDGE", "Structure crossing over water", "I connect two separated shores smoothly."),
        WordEntry("CASTLE", "Fortified medieval stone home", "Towers, gates, and kings belong to me."),
        WordEntry("FOREST", "Dense woodland filled with trees", "Leaves whisper overhead and trails wind beneath me."),
        WordEntry("ISLAND", "Land completely surrounded by water", "Ocean waves ring every edge of me."),
        WordEntry("DESERT", "Arid land of shifting dunes", "Rain rarely visits my sunny golden sands."),
        WordEntry("CANYON", "Deep gorge carved by a river", "Water sculpted my towering striped cliffs."),
        WordEntry("MAGNET", "Object that attracts iron", "My opposite poles pull tightly together."),
        WordEntry("ROCKET", "Vehicle launched into space", "I roar upward on pillars of fire."),
        WordEntry("ENERGY", "Capacity to perform work", "Light, heat, and motion are all forms of me."),
        WordEntry("MOTION", "Act of changing position", "Nothing stays still while I am at work."),
        WordEntry("RHYTHM", "Repeated pattern of beats", "Drums and music dance along to me."),
        WordEntry("MELODY", "Memorable sequence of musical notes", "You hum me long after the song ends."),
        WordEntry("COLORS", "Hues seen in a rainbow", "Red, blue, and gold bring art to life."),
        WordEntry("SHAPES", "Geometric forms like circles", "Triangles, squares, and hexagons belong to me."),
        WordEntry("TARGET", "Goal you aim to hit", "Spot me in the grid to score points."),
        WordEntry("STREAK", "Consecutive run of victories", "Win day after day to keep me alive."),
        WordEntry("TROPHY", "Cup awarded to a winner", "Champions lift me high in victory."),
        WordEntry("SHIELD", "Protective barrier in battle", "I guard against mistakes and danger."),
        WordEntry("SPRINT", "Short burst of top speed", "Dash as fast as you can against the clock."),
        WordEntry("ANSWER", "Solution to a question", "Lock me in when you crack the clue."),
        WordEntry("REASON", "Logical cause or thought", "Use me instead of guessing blindly."),
        WordEntry("MENTAL", "Relating to the mind", "Agility of thought is this kind of strength."),
        WordEntry("VISUAL", "Relating to sight", "Observation tests challenge this sharp sense."),
        WordEntry("ACTIVE", "Energetic and engaged", "Keep your mind this way every single day."),
        WordEntry("BRIGHT", "Filled with light or intelligence", "Describes both a sunny morning and a sharp idea."),
        // Hard (6-7 letters)
        WordEntry("PATTERN", "Ordered repeating arrangement", "Spot my hidden rule to predict what comes next."),
        WordEntry("MYSTERY", "Something difficult to explain", "Clues slowly unravel my secret."),
        WordEntry("CAPTAIN", "Leader guiding a ship or team", "I steer the vessel through stormy seas."),
        WordEntry("JOURNEY", "Long voyage from start to finish", "Every level is a step along me."),
        WordEntry("HORIZON", "Line where sky meets earth", "The sun rises and sets right across me."),
        WordEntry("CRYSTAL", "Clear geometric mineral solid", "My faceted edges sparkle in bright light."),
        WordEntry("ECLIPSE", "Celestial body hiding another", "Day briefly turns to twilight when I occur."),
        WordEntry("GRAVITY", "Force pulling masses together", "I keep planets in orbit and feet on the ground."),
        WordEntry("QUANTUM", "Smallest discrete packet of energy", "Subatomic physics operates at my tiny scale."),
        WordEntry("SYNAPSE", "Junction where neurons communicate", "Brain signals leap across my microscopic gap."),
        WordEntry("INSIGHT", "Sudden deep understanding", "That 'Aha!' moment when everything clicks."),
        WordEntry("BALANCE", "Equal distribution of weight", "Scale pans sit level when they achieve me."),
        WordEntry("FORMULA", "Mathematical rule in symbols", "Plug numbers into me to get an exact result."),
        WordEntry("ALGEBRA", "Math using letters for unknowns", "Find X and Y inside my equations."),
        WordEntry("POLYGON", "Closed flat shape with straight sides", "Triangles, squares, and octagons are all me."),
        WordEntry("DIAMOND", "Sparkling gemstone or rhombus", "Four equal sides or the hardest natural stone."),
        WordEntry("HEXAGON", "Six-sided geometric figure", "Honeybees build their hives from cells of me."),
        WordEntry("OCTAGON", "Eight-sided geometric figure", "Stop signs share my classic outline."),
        WordEntry("PYRAMID", "Monument with triangular faces", "Ancient builders stacked stone blocks to form me."),
        WordEntry("LANTERN", "Portable lamp with a handle", "I glow warmly to guide night travelers."),
        WordEntry("VOLCANO", "Mountain erupting molten lava", "Deep magma rises through my summit crater."),
        WordEntry("GLACIER", "Slow-moving river of ancient ice", "I carve valleys across frozen peaks."),
        WordEntry("MONSOON", "Seasonal wind bringing heavy rain", "Tropical regions await my cooling showers."),
        WordEntry("TORNADO", "Spinning funnel cloud of wind", "I whirl fiercely across stormy plains."),
        WordEntry("PHOENIX", "Mythical bird reborn from ashes", "I rise renewed in golden fire."),
        WordEntry("DOLPHIN", "Clever leaping ocean mammal", "I communicate with clicks and ride bow waves."),
        WordEntry("FALCON", "Fastest diving bird of prey", "I swoop through the sky at blazing speed."),
        WordEntry("PANTHER", "Stealthy sleek wild cat", "I move silently through moonlit jungles."),
        WordEntry("ORCHARD", "Grove planted with fruit trees", "Apples and pears ripen along my neat rows."),
        WordEntry("HARVEST", "Season of gathering ripe crops", "Autumn fills barns during this busy time."),
        // Expert (7-8 letters)
        WordEntry("SEQUENCE", "Ordered list following a rule", "Look at my terms to predict the next value."),
        WordEntry("SOLUTION", "Verified answer to a problem", "Every well-designed puzzle leads to me."),
        WordEntry("STRATEGY", "Careful plan for winning", "Smart players rely on me over luck."),
        WordEntry("CHAMPION", "Winner at the top of the ranks", "Conquer every challenge to earn my title."),
        WordEntry("VELOCITY", "Speed in a specific direction", "Physics measures how fast and which way."),
        WordEntry("SPECTRUM", "Full band of visible light colors", "Sunlight spreads across me from violet to red."),
        WordEntry("FRACTION", "Part of a whole over a denominator", "One half and three quarters are examples of me."),
        WordEntry("EQUATION", "Statement showing two sides equal", "An equals sign bridges my left and right halves."),
        WordEntry("SYMMETRY", "Exact mirror balance across an axis", "Butterfly wings display me beautifully."),
        WordEntry("TRIANGLE", "Three-sided polygon", "My interior angles always total 180 degrees."),
        WordEntry("CYLINDER", "Tube with two circular bases", "Soup cans and batteries share my 3D form."),
        WordEntry("PARALLEL", "Lines that never intersect", "Train tracks run side by side like me."),
        WordEntry("DIAGONAL", "Slanted line linking opposite corners", "I cut a square cleanly into two triangles."),
        WordEntry("SPECTRUM", "Continuous range of wavelengths", "Rainbows display my glowing colorful arc.").let { WordEntry("RADIANCE", "Warm brilliant shine", "A golden crown beams with my bright light.") },
        WordEntry("LABYRINTH", "Intricate network of passages", "Only clever navigation unlocks my center."),
        WordEntry("DISCOVER", "Find something previously unseen", "Explorers and scientists strive to do this."),
        WordEntry("NAVIGATE", "Chart a course to a destination", "Stars and maps help sailors do this."),
        WordEntry("EVALUATE", "Calculate the value of something", "Work through the expression to do this."),
        WordEntry("DEDUCE", "Reach a conclusion from evidence", "Sherlock Holmes uses clues to do this.").let { WordEntry("ABSTRACT", "Based on ideas rather than objects", "Pure math and logic thrive in my realm.") },
        WordEntry("ALTITUDE", "Height above sea level", "Airplanes climb smoothly to cruising height."),
        WordEntry("MAGNITUDE", "Size or strength of a quantity", "Astronomers measure star brightness with me."),
        WordEntry("MOMENTUM", "Mass multiplied by velocity", "A rolling snowball builds more of me."),
        WordEntry("PENDULUM", "Swinging weight keeping steady time", "Grandfather clocks tick to my rhythmic arc."),
        WordEntry("STARLIGHT", "Glow arriving from distant suns", "It travels years through space to reach your eyes."),
        WordEntry("TREASURE", "Hidden chest of precious rewards", "Maps marked with an X lead to me."),
        WordEntry("GUARDIAN", "Protector watching over something", "I keep vaults and secrets safe."),
        WordEntry("ARTIFACT", "Ancient object crafted by humans", "Museums preserve me from bygone eras."),
        WordEntry("CONQUEST", "Triumph over a daunting challenge", "Persistence turns hard levels into me."),
        WordEntry("EUPHORIA", "Intense feeling of joyful triumph", "Solving a master riddle sparks me."),
        // Master (8-9 letters)
        WordEntry("ALGORITHM", "Step-by-step problem-solving recipe", "Computers follow my exact logical steps."),
        WordEntry("DEDUCTION", "Reasoning from general rules to facts", "Eliminate impossibilities to practice me."),
        WordEntry("COGNITION", "Mental action of acquiring knowledge", "Memory, perception, and reasoning build me."),
        WordEntry("PRECISION", "Exactness and high accuracy", "Watchmakers and archers rely on me."),
        WordEntry("BRILLIANT", "Exceptionally clever or luminous", "A dazzling idea earns this glowing word."),
        WordEntry("CHALLENGE", "Demanding test of ability", "Brain Battle brings a fresh one every day."),
        WordEntry("KNOWLEDGE", "Information gained through learning", "Read, explore, and train to grow me."),
        WordEntry("DISCOVERY", "Act of uncovering something new", "Curiosity opens the door to me."),
        WordEntry("DIMENSION", "Measurable extent like width or height", "Length, width, and depth are three of me."),
        WordEntry("FREQUENCY", "Number of waves per second", "Higher pitch means more of me in sound."),
        WordEntry("LIGHTNING", "Brilliant bolt of sky electricity", "I flash brightly before thunder rumbles."),
        WordEntry("TELESCOPE", "Optical instrument viewing distant stars", "Point my lenses skyward to inspect craters."),
        WordEntry("SATELLITE", "Object orbiting a larger planet", "The Moon is Earth's natural example of me."),
        WordEntry("ASTRONOMY", "Scientific study of celestial objects", "Stargazers study galaxies through my lens."),
        WordEntry("GEOGRAPHY", "Study of Earth's lands and features", "Continents, rivers, and capitals belong to me."),
        WordEntry("CHEMISTRY", "Science of elements and reactions", "Atoms bond and transform in my laboratory."),
        WordEntry("EVOLUTION", "Gradual development over time", "Continuous improvement reflects me."),
        WordEntry("HARMONIZE", "Bring different parts into agreement", "Voices blend smoothly when they do this."),
        WordEntry("INVENTION", "Brand-new device or clever creation", "The lightbulb was a world-changing example."),
        WordEntry("PERCEIVE", "Notice carefully through the senses", "Sharp observers quickly do this to tiny details."),
        WordEntry("ARCHITECT", "Designer of buildings and spaces", "I draft blueprints before bricks are laid."),
        WordEntry("RESONANCE", "Reinforced vibration at natural pitch", "Strings sing louder when waves align in me."),
        WordEntry("CATALYST", "Substance that speeds up a reaction", "I spark rapid change without being used up."),
        WordEntry("KINETICS", "Branch of physics studying motion", "Rolling gears and falling objects obey my laws."),
        WordEntry("PARADIGM", "Classic model or framework of ideas", "Breakthrough science shifts me completely."),
        WordEntry("SYNERGY", "Combined effort greater than its parts", "Teamwork unlocks more power through me."),
        WordEntry("PINNACLE", "Very highest summit of achievement", "Grandmasters reach me after conquering every test."),
        WordEntry("NEXUS", "Central hub connecting many paths", "All routes meet together right at my core."),
        WordEntry("ZENITH", "Highest point directly overhead", "At noon the sun climbs toward me."),
        WordEntry("VORTEX", "Whirling spiral of fluid or energy", "Water spins rapidly into my swirling center."),
        WordEntry("SOLSTICE", "Longest or shortest day of the year", "Summer and winter peak on my special date."),
        WordEntry("EQUINOX", "Day when light and dark are equal", "Spring and autumn begin on my balanced date."),
        WordEntry("MINERAL", "Natural inorganic crystalline solid", "Quartz, mica, and feldspar are types of me."),
        WordEntry("FOSSIL", "Ancient life preserved inside stone", "Dinosaurs left impressions in rock as me."),
        WordEntry("CHRONICLE", "Detailed historical record of events", "Historians write me in exact time order."),
        WordEntry("OBSIDIAN", "Glossy black volcanic glass", "Fast-cooling lava hardens into my sharp sheen."),
        WordEntry("SAPPHIRE", "Deep royal blue precious gemstone", "My brilliant azure gleam adorns royal crowns."),
        WordEntry("EMERALD", "Vibrant green precious gemstone", "Rich forest green light shines from my facets."),
        WordEntry("TOPAZ", "Golden or sky-blue crystalline gem", "I glint like captured sunlight inside jewelry."),
        WordEntry("QUARTZ", "Crystal that keeps watches accurate", "I vibrate steadily inside modern wristwatches."),
        WordEntry("NEBULA", "Giant cosmic cloud of star-forming dust", "New suns ignite inside my colorful clouds."),
        WordEntry("QUASAR", "Ultra-bright distant galactic core", "I outshine whole galaxies across billions of light years."),
        WordEntry("PULSAR", "Rapidly spinning lighthouse star", "I sweep steady radio beams through deep space."),
        WordEntry("ASTEROID", "Rocky body orbiting the Sun", "Millions of me circle between Mars and Jupiter."),
        WordEntry("METEOR", "Streak of light from a falling space rock", "Wish upon me as I flash across midnight skies."),
        WordEntry("AURORA", "Glowing curtains of polar sky light", "Solar particles paint green ribbons across Arctic nights.")
    )

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.Word {
        val rng = Random(levelId * 44497 + modeIndex * 10007)
        val entry = wordList[(modeIndex - 1) % wordList.size]
        val word = entry.word
        val variant = WordVariant.entries[(modeIndex - 1) % WordVariant.entries.size]

        return when (variant) {
            WordVariant.UNSCRAMBLE -> {
                var scrambled = word.toList().shuffled(rng)
                if (scrambled.joinToString("") == word && word.length > 1) {
                    scrambled = word.drop(1).toList() + word.first()
                }
                GamePuzzle.Word(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Unscramble #$modeIndex",
                    variant = variant,
                    clue = entry.clue,
                    displayPrompt = "Tap the letters in order to unscramble the hidden ${word.length}-letter word:",
                    answerWord = word,
                    letterTiles = scrambled,
                    hint = "Starts with '${word.first()}' and ends with '${word.last()}'.",
                    explanation = "Unscrambled word: $word (${entry.clue})."
                )
            }
            WordVariant.MISSING_LETTERS -> {
                val hideCount = if (word.length <= 5) 2 else 3
                val hideIndices = word.indices.shuffled(rng).take(hideCount).toSet()
                val masked = word.mapIndexed { idx, c -> if (idx in hideIndices) '_' else c }.joinToString(" ")
                val neededChars = hideIndices.sorted().map { word[it] }
                val decoyChars = ('A'..'Z').filter { it !in word }.shuffled(rng).take(3)
                val bank = (neededChars + decoyChars).shuffled(rng)
                GamePuzzle.Word(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Missing Letters #$modeIndex",
                    variant = variant,
                    clue = entry.clue,
                    displayPrompt = masked,
                    answerWord = neededChars.joinToString(""),
                    letterTiles = bank,
                    hint = "Fill the $hideCount blank(s) in order to spell a word meaning: ${entry.clue}.",
                    explanation = "The complete word is $word!"
                )
            }
            WordVariant.HIDDEN_WORD -> {
                val prefixLen = rng.nextInt(2, 4)
                val suffixLen = rng.nextInt(2, 4)
                val noiseChars = ('A'..'Z').toList()
                val stream = buildString {
                    repeat(prefixLen) { append(noiseChars.random(rng)) }
                    append(word)
                    repeat(suffixLen) { append(noiseChars.random(rng)) }
                }
                val distractors = wordList.filter { it.word != word && it.word.length in (word.length - 1)..(word.length + 1) }
                    .shuffled(rng)
                    .take(3)
                    .map { it.word }
                val options = (distractors + word).shuffled(rng)
                GamePuzzle.Word(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Hidden Word #$modeIndex",
                    variant = variant,
                    clue = "Clue: ${entry.clue}",
                    displayPrompt = stream.toList().joinToString(" · "),
                    answerWord = word,
                    letterTiles = emptyList(),
                    options = options,
                    correctOptionIndex = options.indexOf(word),
                    hint = "Look inside the letter stream starting around position ${prefixLen + 1}.",
                    explanation = "$word was hidden inside $stream!"
                )
            }
            WordVariant.WORD_RIDDLE -> {
                val distractors = wordList.filter { it.word != word }.shuffled(rng).take(3).map { it.word }
                val options = (distractors + word).shuffled(rng)
                GamePuzzle.Word(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Word Riddle #$modeIndex",
                    variant = variant,
                    clue = "Solve the riddle",
                    displayPrompt = entry.riddle,
                    answerWord = word,
                    letterTiles = emptyList(),
                    options = options,
                    correctOptionIndex = options.indexOf(word),
                    hint = "Think of a ${word.length}-letter word related to: ${entry.clue}.",
                    explanation = "The riddle describes $word — ${entry.clue}."
                )
            }
        }
    }
}
