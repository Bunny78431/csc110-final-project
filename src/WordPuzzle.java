// The room 1 six-letter word puzzle (the answer is REVEAL). It checks guesses, colors letters
// green/yellow/gray, and blocks gray letters. Its only saved state is the list of guesses (D13, D23).
import java.util.ArrayList;

public class WordPuzzle {
    public static final String ANSWER = "reveal";
    public static final int LENGTH = 6;
    public static final char GREEN = 'G';
    public static final char YELLOW = 'Y';
    public static final char GRAY = 'X';

    private static final String WORD_LIST = "absent accept access across action active actors admire advice afford afraid "
            + "agency agenda almost always amount anchor animal answer anyone appeal appear arctic around arrive "
            + "artist asleep attach attack attend autumn avenue badger banana bandit banner barely barrel basket battle "
            + "beauty become before behave behind belong better beyond bishop bistro bitter blazer blonde bloody "
            + "border borrow bother bottle bottom bounce branch breath breeze bridge bright broken bronze bubble "
            + "bucket budget bundle burden butter button cabins camera candle canvas carpet carrot castle casual "
            + "cattle center chance change charge cheese cherry choice choose church circle client closed closet "
            + "coffee collar colony colors column combat comedy commit common cookie copper corner costly cotton "
            + "county couple course cousin cradle create credit crisis cruise custom damage dancer danger daring "
            + "dealer debate decade decide defeat defend degree demand denial depend desert design desire detail "
            + "device devote dinner direct divide doctor dollar donkey double dragon drawer dreamy driven driver "
            + "during easily eating editor effect effort eighth either eleven elbows emerge empire employ enable "
            + "ending energy engage engine enjoys entire escape estate evolve exceed except excite excuse expand "
            + "expect expert export extend fabric facing factor fairly fallen family famous farmer faster father "
            + "fellow female figure finger finish flight flower flying follow forest forget formal fossil frozen "
            + "fruity future galaxy garage garden gentle giggle ginger glossy golden gospel gotten govern grassy "
            + "ground growth guilty guitar hammer handle happen harbor hardly health heaven height helmet hidden "
            + "highly hockey holder hollow honest hoping horror humble hunger hunter hungry ignore impact import "
            + "income indeed indoor infant inform injury insect inside invite island itself jacket jersey jigsaw "
            + "jockey joyful jumble jungle junior kettle kidney kindly kitten ladder lately latter laughs launch "
            + "lawyer leader league leaver legacy legend lemons lesson letter lights likely linear liquid listen "
            + "little lively living locked lonely lovely lovers locket luxury magnet maiden manner marble margin "
            + "marine market master matter meadow medium melody member memory mental mentor merely middle mighty "
            + "minute mirror mobile modern modest moment monkey mostly mother motion museum muffin myself narrow "
            + "nation nature nearby nearly needle nephew nickel nobody normal notice number object obtain office "
            + "online option orange orchid origin outfit oxygen palace parade parcel parent parrot pastel peanut "
            + "pebble pencil people pepper period permit person petals pickle picnic pillow planet player please "
            + "pledge plenty pocket poetry poison police polish poster potato powder praise prayer pretty prince "
            + "prison profit prompt proper public puddle punish puppet purple puzzle rabbit racket random rarely "
            + "rather reader really reason recall recent recipe record reduce reform refuse regard region relate "
            + "relief remain remedy remind remote remove render rental repair repeal repeat replay report rescue "
            + "resort result retail retire return reveal review reward rhythm ribbon riddle rocket rubber ruined "
            + "sacred saddle safety salmon sample saving scarce scared school scream screen script search season "
            + "second secret sector secure seldom select seller senior sensor serene series settle shadow shield "
            + "should shower shrimp signal silent silver simple singer single sister sketch slight smooth snakes "
            + "soccer social socket sodium soften solely sorrow source speech sphere spider spirit spoken spring "
            + "square stable statue steady stolen strain stream street strict stripe strong studio submit sudden "
            + "suffer summer summit sunset supply surely survey sweets switch symbol system tablet talent target "
            + "teapot temple tender tennis thanks theory thirty thread thrill throat ticket timber tissue toggle "
            + "tomato tongue toward travel treaty tricky trophy trusty tunnel turtle twelve twenty unfold unique "
            + "unless unlock update upward useful valley values velvet vendor verify versus victim violet virtue "
            + "vision visual volume voyage waffle wallet walnut wander warmth wealth weapon weekly weight wicked "
            + "window winter wisdom within wizard wonder wooden worker worthy writer yellow yogurt zipper";
    // More accepted guesses, so most everyday 6-letter words work.
    private static final String MORE_WORDS = ""
            + "abound abroad abrupt absorb accent accord accuse acidic acting adjust adored adults advent advert aerial "
            + "affair affect afield agreed aiming airbag airing airway akimbo alarms albums alcove alerts allege allies "
            + "allows almond alpine amazed amazes ambush amends amidst amused anemic angels angled angler angles angora "
            + "ankles annual anthem antics apples arcade arched arches argued argues arisen arises armful armies armour "
            + "arrest arrows ascend ashore aspect assert assess assets assign assist assume assure asthma astray atomic "
            + "attics attire audits augury author avails avatar avoids awaits awaken awakes awards awhile babble babies "
            + "backed backup baffle bagels bailed baking ballad ballet ballot bamboo banged bangle banish banjos banked "
            + "banker barber barges barked barley barons basics basins basked bathed bathes batons batted batter beacon "
            + "beaded beagle beaker beamed beards bearer beasts beaten beaver bedbug beetle befall beggar begins behold "
            + "beings belief belles bellow belted bemoan benign berate berets berths beside bested bestow betray bettor "
            + "bewail bezels bicker bidder bigger bikers biking billed billow binder biopsy birdie births bisect bitten "
            + "blamed blames blazed bleach bleary blends blight blinds blinks blithe blocks blokes blooms blouse blower "
            + "bluest bluffs blunts blurry boards boasts bobbin bodice bodies boiled boiler bolder boldly bolted bombed "
            + "bonded bonnet bonsai booked boomer boosts booted boring bosses botany boughs bought bounds bounty bovine "
            + "bowled bowler boxers boxing braced braids brains brakes brands brassy bravos brawls brazen breads breaks "
            + "breast breezy brewer bribes bricks brides briefs brines brings brinks broach brogue broker bronco brooch "
            + "brooks broths browns browse bruise brunch brunts brushy brutal bubbly buckle budded buffer buffet bugled "
            + "bugler bugles builds bulged bulges bulked bullet bumble bumped bumper bunker burger burial buried burlap "
            + "burned burner burrow bursts bushel busier busily bustle butler buying buzzer bygone bypass cabana cabbie "
            + "cables cactus caddie cadets cajole caking calico called caller callus calmed calmer calmly camels cameos "
            + "campus canals cancel candid candor canine canned cannon canopy canter canyon capers captor carafe carbon "
            + "carded careen career carers caress caring carols carped carton carved carver carves casino casket caster "
            + "catchy catnap catnip caught causal caused causes caving cavity celery cellar cement censor cereal chafed "
            + "chains chairs chalet chalky champs chants chapel charms charts chased chaser chasms chatty cheapo cheats "
            + "checks cheeks cheeky cheers chests chewed chiefs chills chilly chimes chimps chinos chirps choirs choked "
            + "choker chomps choppy chorus chosen chowed chrome chunks chunky churns cinema cipher circus citrus claims "
            + "clammy clamps clangs clasps clause clawed cleans clears clench clergy clerks clever cliche clicks cliffs "
            + "climbs clinch clings clingy clinic clique cloaks clocks clones closer cloths clouds cloudy clover clowns "
            + "clucks clumps clumsy clutch coasts coated coaxed cobalt cobweb cocoon coding coffin cogent coiled coined "
            + "collie combed comets comfit comics coming commas comply concur condor conker convoy cooked cooker cooled "
            + "cooler copied copier copies corals corded cordon corgis corked corset cosmic cosmos coughs counts coupon "
            + "courts covers coward cowboy coyote crabby crafts crafty cranes cranky crater crates craved craves crawls "
            + "crayon crazed creaks creaky creams creamy crease credos creeds creeks creeps creepy crests crisps crispy "
            + "critic croaks crocus crooks crowds crowns cruder crumbs crunch crusts crusty cuddle cuddly cudgel cupful "
            + "curbed curdle curfew curing curled curler curtsy curved curves cuties cutlet cutter cycled cycles cymbal "
            + "dabble dagger dahlia dainty dampen damsel dances dandle dangle dapper darken darker darkly darted dashed "
            + "dashes dating dawned dazzle deadly deafen dearer dearly deaths debris debtor debuts decals decays deceit "
            + "decent decked decode deduce deemed deepen deeper deeply deface defect defied deform deftly defuse delays "
            + "delete delude deluge deluxe delved demise demons denims dented depart depict deploy deputy derail deters "
            + "detest detour devils devour dialed dialog diaper diesel differ digest digits dilute dimmed dimmer dimple "
            + "dinghy dining dipper direly dirges dishes dismal dismay disown distil divers divert divine diving docile "
            + "docked dodged dodger dogged doings dollop domain domino donate donned donors doodle doomed dotted doubts "
            + "dourly dovish downed dozens drafts drafty drains drapes drawls dreads dreams dreary drench dressy drifts "
            + "drills drinks drippy drives drolly droned drones drools droops droopy dropsy drowns drowsy drudge dryers "
            + "dubbed ducked ducted duffel dugout dulcet dumped dunked duplex duress dusted duster dwarfs dwells dyeing "
            + "eagles earful earned earner earthy easier easing eaters echoed echoes eclair edging edible edited effigy "
            + "eggnog elated elders eldest elects elicit elixir eloped embark embers emblem embody emboss embryo emoted "
            + "emotes endear endure enfold engulf enigma enjoin enlist enmity enough enrage enrich enroll ensign ensued "
            + "ensure entail enters entice entity entomb entree envied envies envoys enzyme epochs equals equate equine "
            + "equity erased eraser erects errand errant erupts escort essays ethics evaded evenly evicts evoked evokes "
            + "exacts exalts excels exerts exhale exhort exiled exists exited exotic expels expire expose extent extras "
            + "eyelet eyelid fables facade facial facile faders faiths fakers faking falcon fallow falter famine fanned "
            + "farmed fasted fasten fathom fatten faucet faults faulty fawned feared feasts feeble feebly feeder feisty "
            + "feline felony fenced fences fender ferret ferris fervor festal fester feudal fibers fickle fiddle fidget "
            + "fields fiends fierce fiesta filler fillet filmed filter filthy finale finals finder finely finest firing "
            + "firmly fiscal fished fisher fitful fitted fixate fizzle flagon flails flaked flakes flamed flames flanks "
            + "flared flares flashy flasks flatly flawed flecks fleece fleets flexed flicks flimsy flinch flings flints "
            + "flirty floats flocks floods floors floppy floral florid floury flowed fluent fluffy fluids flurry flutes "
            + "foamed fodder foiled folded folder folios folksy fondly fondue foodie fooled forage forbid forced forces "
            + "forged forger forgot forked format formed former foster fought fouled fourth framed frames franks frayed "
            + "freaks freely freeze frenzy fresco friend fright frills frilly fringe frisky frocks frolic fronds fronts "
            + "frosty frowns frugal fruits fudged fueled fulfil fuller fumble funded fungal fungus funnel furled furore "
            + "furrow fusion futile gadget gaggle gained gainer gallon gallop gamble gaming gander gaping garbed gargle "
            + "garish garlic garner garter gasped gather gauged gauges gazebo gazing geared geckos gelato gender genial "
            + "genius gently gentry geyser ghosts giants gibber giblet gifted gilded girdle giving glance glared glares "
            + "glazed glazes gleams gleans glided glider glides glints global gloomy gloved gloves glowed glower gluing "
            + "gnarly gnawed goalie gobble goblet goblin golfer goners gopher gorged gorges gossip gouged gourds gowned "
            + "graced graces graded grader grades grains grainy granny grants grapes graphs grasps grated grater grates "
            + "gravel graves gravid grazed grazes grease greasy greats greedy greens greets griefs grieve grille grills "
            + "grimed grimly grinds griped gripes grippy groans groggy grooms groove groovy groped groups grouse grovel "
            + "grower growls grubby grudge grumpy grunts guards guests guided guides guilds guises gulped gummed gunner "
            + "gurgle gusher guzzle gypsum habits hacked haggle hailed hairdo halted halter halves hamlet hamper handed "
            + "hangar hanged hanger harken harmed harped harrow hassle hasten hatbox hatred hauled hauler haunts havens "
            + "having hawker hazard hazily hazing headed header healed healer heaped hearse hearth hearts hearty heated "
            + "heater heaved heaves hectic hedged hedges heeded heeled hefted helium helped helper hemmed herbal herded "
            + "hereby herein heresy hermit heroes heroic herons hiccup hiding higher hijack hiking hinder hinged hinges "
            + "hinted hipped hippie hiring hissed hither hitter hoards hobble holdup homely homing honors hooded hoodie "
            + "hoofed hooked hooray hopped hopper horrid horses hosted hostel hotdog hotels hourly housed houses hovels "
            + "hovers howled hubbub huddle hugely hugged humane humans humbly hummed humors hunted hurdle hurled hurtle "
            + "hushed husked hustle hybrid hymnal hyphen icicle iconic ideals idioms idling ignite iguana images imbibe "
            + "immune impair impale impart impede impish impose impure inborn inched inches indent indigo induce infect "
            + "infirm inflow ingest inhale inject injure inking inlaid inland inlets inmate innate inning inputs insane "
            + "insert insist insole instep insult insure intact intake intend intent intern intone invade invent invest "
            + "invoke inward iodine ironed ironic issued issues itched itches jabbed jackal jagged jaguar jailed jammed "
            + "jangle jargon jarred jaunts jaunty jester jetted jewels jiggle jingle jinxed jitter jobber joined joiner "
            + "joints joking jolted jostle jotted jovial joyous judged judges juggle juices jumped jumper junked jurors "
            + "justly kayaks keenly keeper kelpie kernel keypad kicked kicker kidded kidnap killer kilted kindle kingly "
            + "kissed kisses knacks kneads kneels knifed knight knives knobby knocks knotty kosher labels labors lacked "
            + "ladies ladled ladles lagged lagoon lambda lament lances landed lander lapdog lapsed lapses laptop larder "
            + "lariat larvae lasers lashed lashes lassie lasted lastly latent laurel lavish lawful layers laying layout "
            + "lazily leaded leaden leafed leaked leaned leaped learnt leased leaves ledger leeway legion lender length "
            + "lenses lesser lethal levels levers liable libels lichen licked lifted lifter liking limber limits limped "
            + "linens linger lining linked lintel lipids liquor listed litany litter lizard loaded loader loafer loaned "
            + "loathe lobbed locale locals locate locker lodged lodges lofted logged logjam loiter longed longer looked "
            + "loomed looped loosen looser looted lorded losing lotion louder loudly lounge louvre loving lowers lowest "
            + "lucked lulled lumber lumped lunacy lunged lunges lurked lusted lustre lyrics macaws madame madden madder "
            + "madman maggot magics magpie mailed mainly makers makeup making malice mallet mammal manage manger mangle "
            + "mangos maniac manned manors mantle manual maples marked marker marlin marred marrow marshy marten martyr "
            + "marvel mascot masked masons massed masses mating matted mature mauled meager meanly measly meddle medics "
            + "medley mellow melons melted memoir menace mended merger merits meshed meteor method metric mettle mewing "
            + "midday midway mildew mildly milked miller mimics minced minded minder mingle minnow minors minted minuet "
            + "mirage misery misfit mishap misled missed missus mister misuse mitten mixers mixing moaned mobbed mocked "
            + "modify module moguls molded molten monies months moored mooted mopped morale morals morbid morsel mortal "
            + "mortar mosaic mosque motels motifs motive motley motors mottos mounds mounts mourns mouses mousse mouths "
            + "mouthy moving mowers mowing mucked muddle muffle mugged mulled mumble murals murder murmur muscle musing "
            + "musket mussel muster mutant mutate mutely mutiny mutter mutton mutual muzzle myriad mystic nabbed nagged "
            + "nailed namely naming napkin napped native natter naught nausea neared nearer neatly nebula nectar needed "
            + "negate neighs nerves nested nestle netted nettle neural neuron newbie newest nibble nicely nicest nicked "
            + "nieces nights nimble nimbly nipped nobler nobles nodded noises nomads noodle nosily notary notion nougat "
            + "novels novice nozzle nuance nudged nudges nugget numbly nursed nurses nutmeg nuzzle oafish obeyed oblige "
            + "oblong occult occupy oceans ocelot octave oddest oddity offend offers offset oldest oldies omelet onions "
            + "onrush onside onward opened opener openly operas opined oppose optics opting oracle orally orbits ordain "
            + "ordeal orders organs orient oriole ornate orphan ostler others otters ounces ousted outbid outcry outdid "
            + "outing outlaw outlet output outran outrun outset outwit overdo overly owners owning oxford oxides oyster "
            + "pacers pacing packed packer packet padded paddle paella pagans pagers paging pained paints paired pajama "
            + "palate paling palled pallet pamper panels panics pantry papers pardon pariah parish parity parked parley "
            + "parlor parody parsec parsed partly pastas pasted pastor pastry patchy patent pathos patina patios patrol "
            + "patron patted patter paused pauses paving pawned payday paying peachy peaked pealed pearls pebbly pecked "
            + "pedals peddle peeked peeled peered pegged pelted penned perish perked pertly peruse pester petite petrol "
            + "petted pewter phased phases phobia phoned phones phonic photon phrase pianos picked picker picket pieced "
            + "pieces pierce piffle piglet pigsty pilfer pillar pilots pimple pinata pinkie pinned pistol piston pitchy "
            + "pitied pities pivots pixels pixies placed placid plague plaids plains plaits planar planed planes planks "
            + "plants plaque plasma plated plates played pleads pleats pliers plight plinth plonks plough plover plucky "
            + "plumes plunge plural plushy podium poetic pointy poised poises pokers poking polder polite polled pollen "
            + "pomade pommel ponder ponies poodle pooled popped popper poppet porous portal ported porter posing posted "
            + "potion potter pounce pounds poured pouted powers prance prawns prayed preach precis prefer prefix prided "
            + "priest primal primer prints priors prissy privet prized prizes probed probes prongs proofs propel proved "
            + "proves prowls prudes pruned prunes pucker puffed puffin pulled pulley pulped pulpit pulsar pulsed pulses "
            + "pumice pummel pumped punchy pundit punted pupils purely purest purged purify purist purred pursed purses "
            + "pursue pushed pusher pushes putter pylons python quaint quakes qualms quarry quarts quaver queasy queens "
            + "quench quests quiche quiets quilts quince quirks quirky quiver quotas quoted quotes rabble racers racial "
            + "racing racked radars radios radish radius raffle rafted rafter ragged raided raider railed rained raised "
            + "raises raisin raking ramble ramped ramrod rancid ranged ranger ranges ranked ransom ranted rapids rarest "
            + "rarity rascal rashes rasped raters rating ratios ratted rattle ravage ravens ravine raving ravish razors "
            + "reacts realms reaped reaper reared rearms rebels rebind reboot reborn rebuff rebuke recant recede recess "
            + "recite reckon recoil recoup redden redeem redraw reeled refers refill refine reflex refuel refuge refund "
            + "regain regale regent reggae regime regret rehash reheat reigns reined reject rejoin relaid relays relent "
            + "relics relied relies relish relive reload remade remake remark remiss rename renews rennet renown rented "
            + "reopen repaid repast repent repose repute reread reseal resent reside resign resist resume retain retake "
            + "retina retold retort reused revamp revels revere revile revise revive revoke revolt rewind reword rework "
            + "rhymes ribbed richer riches richly ridden riders ridged ridges riding rifles rifted rigged righty rigour "
            + "rimmed ringer rinsed rinses rioted ripens ripest ripple rising risked ritual rivals rivers roadie roamed "
            + "roared roasts robbed robber robins robots robust rocked rocker rodent rogues roller romped roofed rookie "
            + "roomed rooted rosary rosier rotate rotten rotund rouges roughs rounds roused router routes roving rowers "
            + "rowing rubbed rubble rubies rudder rudely rueful ruffle rugged rulers ruling rumble rumors rumple rumpus "
            + "runner runway rushed rushes russet rusted rustic rustle sachet sacked sadden safari safely safest sagged "
            + "sailed sailor saints salads salami salary saline saliva salons saloon salted salute sandal sanded sander "
            + "sanely sanest sanity sashes satiny satire saucer sauces savage savant savers savior savory sawing saying "
            + "scabby scalds scaled scales scalps scampi scanty scarfs scenes scenic scents schema scheme scions scoffs "
            + "scolds scones scoops scoots scopes scorch scored scorer scores scorns scotch scouts scowls scrape scraps "
            + "scrawl screws scribe scroll scrubs scruff sculpt scurry scythe sealed sealer seamed seance seared seated "
            + "sedans seduce seeded seeing seeker seemed seeped seesaw seethe seized senate sender sensed senses sentry "
            + "sequel serial sermon serums served server serves sesame settee setter severe sewage sewing sexton shabby "
            + "shacks shaded shades shafts shaggy shaken shaker shakes shaman shamed shames shanty shaped shapes shards "
            + "shared shares sharks shaved shaver shawls sheafs shears sheath sheave sheets shells shifts shifty shined "
            + "shines shinny shirts shiver shoals shocks shoddy shoots shores shorts shouts shoved shovel shoves showed "
            + "shrank shreds shrewd shriek shrift shrill shrine shrink shroud shrubs shrugs shrunk shucks shunts shying "
            + "sicken sickly siding sieges sifted sighed sights signed signer signet silage silken silted simian simile "
            + "simmer simper simply sinews sinewy singed sinker sinned sinner siphon sipped sirens sitcom siting sitter "
            + "sizing sizzle skated skater skates skeins skewed skewer skiers skiing skills skimpy skinny skirts skulks "
            + "skulls skunks slacks slalom slangy slants slated slates slaved slaves slayer sleazy sledge sleeps sleepy "
            + "sleety sleeve sleigh sleuth sliced slicer slices slicks slider slides slimed slings slinky sliver slogan "
            + "sloped slopes sloppy sloths slouch slowed slower slowly sludge sluice slumps slurry slushy smarts smears "
            + "smells smelly smiled smiles smirks smithy smocks smoggy smoked smoker smokes smooch smudge smudgy smugly "
            + "snacks snails snaked snappy snared snares snarls snatch sneaky sneers sneeze sniffs sniffy sniped sniper "
            + "snipes snitch snooze snored snores snorts snotty snouts snowed snugly soaked soared sobbed sobers socked "
            + "sodden softer softly soiled solace solder solemn solids soloed sonata sonnet sooner soothe sordid sorely "
            + "sorted sought sounds soured spaced spacer spaces spades spared spares sparks sparky sparse spasms spawns "
            + "speaks spears specks speeds speedy spells spends spiced spices spiels spiked spikes spills spinal spines "
            + "spiral spited splash spleen splint spoils spokes sponge spongy spoofs spooky spools spoons sports sporty "
            + "spotty spouse sprain sprang sprawl sprays spread sprigs sprint sprite sprout spruce sprung spurns spurts "
            + "squads squall squash squats squawk squeak squeal squids squint squire squirm squirt stacks stages stains "
            + "stairs stakes stalls stamps stance stands staple stared starts starve stated states static status stayed "
            + "steaks steals steams steamy steeds steely steeps steers stench steppe stereo sticks sticky stifle stigma "
            + "stiles stills stilts stingy stinks stints stitch stocks stocky stodgy stoked stomps stoned stones stooge "
            + "stools stoops stored stores storks storms stormy stoves strafe strait strand straps strata straws streak "
            + "stress strewn stride strife strike string strips strive strobe strode stroke stroll strove struck strums "
            + "strung stubby stucco stuffy stumps stumpy stupid sturdy styled styles stylus subdue subtle subway sucked "
            + "suckle sugars sugary suited suites sulked sullen sultan sultry summed summon sunbed sundry sunken sunlit "
            + "sunned superb supine supper supple surest surfed surfer surged surges suture swamps swampy swanky swarms "
            + "swathe swayed swears sweats sweaty sweeps swells swerve swills swings swirls swirly swivel swoons swoops "
            + "swords syntax syrups syrupy tabbed tables tacked tackle tactic tagged tailed tailor taints takers taking "
            + "talcum talked talker taller tallow tamely tamper tandem tangle tangos tanked tanker tapped tariff tarmac "
            + "tarots tartan tartly tasked tassel tasted taster tastes tattle tattoo taught taunts tavern tawdry taxing "
            + "teacup teamed teared teased teaser teases tedium teemed teeter teethe temper tenant tended tendon tenors "
            + "tensed tenses tented tenure terror tested tether thatch thawed thefts theirs theism themed thesis thieve "
            + "thighs things thinly thirds thirst thongs thorns thorny though thrash threat thresh thrice thrift thrive "
            + "throbs throne throng thrown throws thrums thrust thumbs thumps thusly thwart ticked tickle tidbit tidied "
            + "tidier tidies tidily tiered tiffed tights tilted timbre timely timers timing tinder tingle tinker tinkle "
            + "tinsel tinted tipped tiptoe tirade tiring titans titled titles tittle toasts toasty tocsin toddle toffee "
            + "toiled toilet tokens tolled tombed tomboy tomcat tonics tooted topple torpid torque torrid tossed totals "
            + "toting toucan touche touchy toughs toured tourer towels towers towing toxins traced tracer traces tracks "
            + "traded trader trades tragic trails trains traits tramps trance trashy trauma trawls treads treats treble "
            + "tremor trench trends trendy triads trials tribal tribes tricks trifle trills trimly tripod trivia trolls "
            + "troops tropic trough troupe trowel truant trucks truest truism trumps trunks trusts truths trying tubers "
            + "tucked tufted tugged tulips tumble tumors tumult tundra tuners tuning turban turkey turned turner turnip "
            + "turret tussle tutors tuxedo twangs tweaks tweets twined twinge twirls twists twisty twitch tycoon typing "
            + "tyrant udders uglier ulcers umpire unable unbend unbent unbind unbolt uncles uncoil uncork undies undone "
            + "unduly unease uneasy uneven unfair unholy unhook unions unison united unites unkind unlike unload unmade "
            + "unmask unpack unpaid unplug unreal unrest unroll unsafe unseal unseen unsung untidy untied unties untold "
            + "untrue unused unveil unwell unwind unwise unwrap upheld uphill uphold upkeep uplift upload upmost uppity "
            + "uproar uproot upsets upshot upside uptake uptown upturn upwind urchin urgent urging usable utmost utters "
            + "vacant vacate vacuum vainly valets valued valves vandal vanish vanity vapors varied varies vassal vaster "
            + "vastly vaults vector veered veggie veiled veined veneer vented venues verbal verged verges vermin versed "
            + "verses vessel vested vetoed vetoes vexing viable vicars victor videos viewed viewer vigils vigour vilely "
            + "villas vinyls violas violin vipers virgin visage viscid visits visors vitals vivify vocals voiced voices "
            + "voided volley voodoo vortex voters voting vowels vulgar wadded waddle wading wafers wafted waggle waging "
            + "wagons wailed waists waited waiter waived waiver wakens waking walked walker walled wallop wallow walrus "
            + "waning wanted warble warded warden warmed warmer warmly warned warped warren washed washer wasted waters "
            + "watery waving waxing waylay weaken weaker weakly wearer weasel weaved weaver weaves webbed wedded wedged "
            + "wedges weeded weighs weirdo welded welder wetted whacks whaled whaler whales wheels wheeze wheezy whelps "
            + "whiffs whilst whimsy whined whines whinny whirls whisks whisky whites wholly whoops wicker widely widest "
            + "widget widows wields wigwam wilder wildly willed willow wilted winced winces winded winery winged winger "
            + "winked winner wintry wipers wiping wiring wisely wisest wished wishes withal wither witted wobble wobbly "
            + "woeful wolves wombat wonted wooded woolen worded worked worlds wormed worsen wounds wowing wraith wreath "
            + "wrecks wrench wrests wretch wrings wrists writes wrongs yachts yanked yapped yearly yearns yeasty yelled "
            + "yelped yields yodels yonder youths zapped zealot zebras zenith zeroes zigzag zinger zipped zodiac zombie "
            + "zoning zoomed";
    // split(" ") cuts the long Strings at every space and returns an array of the words.
    private static final String[] WORDS = (WORD_LIST + " " + MORE_WORDS).split(" ");

    private ArrayList<String> guesses;

    public WordPuzzle() {
        guesses = new ArrayList<String>();
    }

    public ArrayList<String> getGuesses() {
        return guesses;
    }

    // Used only when loading a save file: puts back a guess that was already accepted.
    // Guesses from the old 3-letter puzzle are skipped, so old saves still load.
    public void addSavedGuess(String guess) {
        if (guess.length() == LENGTH) {
            guesses.add(guess);
        }
    }

    // Hard mode: after too many guesses the board is wiped and you start over.
    public void clearGuesses() {
        guesses.clear();
    }

    public boolean isSolved() {
        return guesses.size() > 0 && guesses.get(guesses.size() - 1).equals(ANSWER);
    }

    // Returns an error message for the player, or "" if the guess is allowed.
    public String checkGuess(String guess) {
        if (guess.length() != LENGTH) {
            return "Your guess must be exactly " + LENGTH + " letters.";
        }
        if (!isRealWord(guess)) {
            return "\"" + guess.toUpperCase() + "\" isn't in my word list. Try another " + LENGTH + "-letter word.";
        }
        for (int i = 0; i < guess.length(); i++) {
            char letter = guess.charAt(i);
            if (isLetterBlocked(letter)) {
                return "You already know \"" + letter + "\" isn't in the word.";
            }
        }
        return "";
    }

    // Checks the guess; if it's allowed, remembers it. Returns the error or "".
    public String submitGuess(String guess) {
        String error = checkGuess(guess);
        if (error.equals("")) {
            guesses.add(guess);
        }
        return error;
    }

    private boolean isRealWord(String guess) {
        for (String word : WORDS) {
            if (word.equals(guess)) {
                return true;
            }
        }
        return false;
    }

    // Returns one color letter per tile, e.g. "eeeeee" -> "XGXGXX". Greens are found first, then yellows,
    // and each answer letter can only be "used" once, so a repeated letter isn't colored too many times.
    public String colorLetters(String guess) {
        char[] colors = new char[LENGTH];
        char[] answerLeft = ANSWER.toCharArray();
        for (int i = 0; i < LENGTH; i++) {
            colors[i] = GRAY;
            if (guess.charAt(i) == answerLeft[i]) {
                colors[i] = GREEN;
                answerLeft[i] = '-';
            }
        }
        for (int i = 0; i < LENGTH; i++) {
            if (colors[i] != GREEN) {
                int spot = findLetter(answerLeft, guess.charAt(i));
                if (spot != -1) {
                    colors[i] = YELLOW;
                    answerLeft[spot] = '-';
                }
            }
        }
        return new String(colors);
    }

    // Position of the letter in the array, or -1 if it isn't there.
    private int findLetter(char[] letters, char letter) {
        for (int i = 0; i < letters.length; i++) {
            if (letters[i] == letter) {
                return i;
            }
        }
        return -1;
    }

    // Best color this letter has had in any guess: green beats yellow beats gray.
    // Returns ' ' (a space) if the letter hasn't been guessed. The keyboard uses this.
    public char getLetterColor(char letter) {
        char best = ' ';
        for (String guess : guesses) {
            String colors = colorLetters(guess);
            for (int i = 0; i < LENGTH; i++) {
                if (guess.charAt(i) == letter) {
                    char color = colors.charAt(i);
                    if (color == GREEN || (color == YELLOW && best != GREEN) || best == ' ') {
                        best = color;
                    }
                }
            }
        }
        return best;
    }

    // Blocked = gray in some guess and never green or yellow in any guess.
    public boolean isLetterBlocked(char letter) {
        return getLetterColor(letter) == GRAY;
    }
}
