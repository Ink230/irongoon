package lod.irongoon.services.randomizer;

/**
 * Verified retail DRGN1.BIN scripts after SC unpacking. Offsets are in 32-bit words.
 * Follow entry 0's selector to the indexed read at HP band * 4 + rand(100) / 25.
 * Only add scripts after checking the dispatch targets and any indirect escape paths.
 */
record MonsterActionTable(int offset, String sha256) {
    static MonsterActionTable forEnemy(final int enemyId) {
        return switch(enemyId) {
            case 0 -> new MonsterActionTable(2340, "1676ea318faf34dc14bafc2c3f0aaade3b11e5950cdd39c46fda91e6935fa8ca"); // Mantis
            case 1 -> new MonsterActionTable(2807, "d92c92e28673437b955237cfb63249ddee07a2227d6ad11e9a60741cd730d903"); // Scissorhands
            case 2 -> new MonsterActionTable(1969, "60b45e4c3be6886448956c1877e03c94a97acb03373bebc2f2e0b515fa6315a9"); // Spinninghead
            case 3 -> new MonsterActionTable(2216, "56494db62d50d40146d315cbca8d0d3aaadbd112324ed85bc76c77df3b2a7d5f"); // Sandworm
            case 5 -> new MonsterActionTable(2340, "05bcf501fcd5447f4f16dc979d7454cca07b4c8c71e959bbaa65e9c2997e04e7"); // Land Skater
            case 6 -> new MonsterActionTable(2131, "312d8623d477da1296822723ce540f65a2605ca34bbeedee421c0b47232f475f"); // Beastie Dragon
            case 7 -> new MonsterActionTable(2248, "b3d037805a261ffcf2f7f84be1d7b0f1b33d14af8c04c054476dd49c21fd4dcf"); // Manticore
            case 8 -> new MonsterActionTable(2131, "0ff6bd45963542b8e7445545058ab77fb6afb4a9dd90fd51d76f9c2263ccb52b"); // Goblin
            case 11 -> new MonsterActionTable(2174, "024fe2181f1d56eb7c4a67dacf3721dbee917adb9439aa15afc0e9ab1e1f76be"); // Basilisk
            case 12 -> new MonsterActionTable(2314, "06a0216e2499009bd53a2003befd0d0e9641bd7c70eef463a0baf33c025d8e47"); // Flabby Troll
            case 13 -> new MonsterActionTable(2142, "edd85d439362f64095acd7b8e5cf43764655acfaafc98bc28eca885ec8367d4d"); // Evil Spider
            case 16 -> new MonsterActionTable(2560, "812405319895062feb7c7cf2f2812440a56cbbfac83a32303672448199bef985"); // Dragonfly
            case 18 -> new MonsterActionTable(2276, "c36191e25dfea3e863561adbc2aa7c3aca86920c3529e3c1a8c970b8c3fa6487"); // Death
            case 21 -> new MonsterActionTable(2340, "c043c94c36ba7715a7837ec180697e235b4af5d06097b432fbad28c46c502670"); // Assassin Cock
            case 22 -> new MonsterActionTable(2253, "b7e8cd76d51178c70ce36da6e8dc8a6cb9dfd1a5bd0ebef185dc1c27d12d5220"); // Merman
            case 23 -> new MonsterActionTable(2131, "1dab13c93c7ac8a350d52c2f4ba2a0c745d3fe5276029cc08d9e349178831508"); // Glare
            case 29 -> new MonsterActionTable(2418, "17d13c843bc192ee40a17e10ca15c5f3aac8805ef1cd46151528c182929ebc57"); // Roc
            case 30 -> new MonsterActionTable(2131, "9ad0a038166175f0711514d5eb7819e85ac68a0febf4a4fe2185589d148d2e6e"); // Gnome
            case 34 -> new MonsterActionTable(2276, "14c4586712c3f5a9584e29e087bd82e510fe0a9772fe778c12f3efde0047abae"); // Mad Skull
            case 35 -> new MonsterActionTable(2163, "125d6575fc99d9ecf38b3ffb201ddf8989047c30c69a791abf98aa0c7151ea12"); // Run Fast
            case 36 -> new MonsterActionTable(2067, "55dd1af7d2fe4d4af3dcd2e3636db751a778ae1a62ef5211f6eda56d67cd74e2"); // Canbria Dayfly
            case 38 -> new MonsterActionTable(2166, "70eb3965ea671b672dc9191e79f305703fd305a792b2cacb25c72ba853912c69"); // Trent
            case 40 -> new MonsterActionTable(2340, "919bb39d0ea6325cde6e32d91c7f46ef6934a600566c009d4b6cd4b6724641f2"); // Guillotine
            case 44 -> new MonsterActionTable(2131, "f62635e2170e82a055be12c1e72f534508320d6be863c9ec65daf5629ae48c34"); // Puck
            case 47 -> new MonsterActionTable(2459, "36e5e1e309660779668cafda3d4dd44bcba32822cc2a4c1132b4fad94ef7cc21"); // Succubus
            case 48 -> new MonsterActionTable(2131, "919c919fe004cfd3aadd4be7148a3963329f3bd0715524bf7baea2434377417e"); // Mammoth
            case 49 -> new MonsterActionTable(2317, "2261659cd5d84e8009df1017ffd5cfc1efc057de5196deb8d001071f68f30586"); // MetalFang
            case 51 -> new MonsterActionTable(2523, "6c99c0a212bb174e1732ab1e6f9191fc4e807cc0bcbb89454af83ead795dc2f5"); // Wounded Bear
            case 52 -> new MonsterActionTable(2131, "4ff360f958b94f638c0c6f85623aae873283d598c73e62aa760f92ae2be5cac8"); // Erupting Chick
            case 58 -> new MonsterActionTable(2276, "32326c4ca1ec22016720d3e0851a286891c6e41f95f6f81d554449ee0c060e6f"); // Gargoyle
            case 60 -> new MonsterActionTable(2067, "03a5f6dccd18c771d9a97bc0f12becbdf92ac0277a93c69a0b660203dcc78fc6"); // Jelly
            case 61 -> new MonsterActionTable(2131, "b25221c21f810e6569faa0c43290d21cdb31d33f91bd3996f78031e97a03e1ce"); // Spiky Beetle
            case 62 -> new MonsterActionTable(2033, "dc4de504b54a64bd346bae46c09a9febf3e6698203e62384703f63799a6b8a66"); // Slug
            case 63 -> new MonsterActionTable(2131, "9b6d76dec5444dfd7b020e55a433b9f0a603ff84bc177a800a796e76381fbe30"); // Witch
            case 65 -> new MonsterActionTable(2131, "5222918cb52a88019c267dfff572b0a83da5efe7ec39953271f9e7030760ea2c"); // Maximum Volt
            case 66 -> new MonsterActionTable(2314, "d47ddb94d822a64b75423085bf9defbeab33c09a4fbe5aaf8d9a075f85f3b5ba"); // Crystal Golem
            case 67 -> new MonsterActionTable(2142, "cb402dbfafd0ebe555a24942a9e853f27d496986dc1634672cd7b95f090f19c5"); // Rocky Turtle
            case 68 -> new MonsterActionTable(2110, "5b6a959ed0fb6260790c3783bdc3e590066ac201ebedb9860613a55eb8c51c60"); // Crocodile
            case 70 -> new MonsterActionTable(2067, "aa24df3b353c2981a570c215d6f87ef7428b05e132d9ae3a63b850fd214b3d30"); // Magician Bogy
            case 71 -> new MonsterActionTable(2482, "17d5646ffb45008953cb51eeb50748b3256e0015e3310a1445ea834020b0d52e"); // Triceratops
            case 72 -> new MonsterActionTable(2067, "143efaea1b866539ad10fdf6ce68e4542fa2041e89d36db1a335a2a882d71e63"); // Stern Fish
            case 73 -> new MonsterActionTable(2500, "a72e68033724f28f57520cca17d9894427cb2259a6f283c25c5b32fd74babeed"); // Forest Runner
            case 75 -> new MonsterActionTable(2067, "6b3a5576f8fac4841fac79466de13b83f8a29cc141dbc6fba15f69f6c52602fe"); // Scud Shark
            case 77 -> new MonsterActionTable(2314, "60c7755fa5ecdb388d5641471187e249808182fb6794070b2e6a4642580835c4"); // Potbelly
            case 80 -> new MonsterActionTable(2340, "00ebaa63e21a81a49a0d3baf47b79d666310d44d99ac62c3ddaeff1b490ef32c"); // Professor
            case 81 -> new MonsterActionTable(2033, "8b9537f23e59a6a1bd336a4ef1480764c37dafb9f493388576252aee01e94d75"); // Psyche Druid
            case 84 -> new MonsterActionTable(2131, "c87b230b9f7858cd978147dd97dfab7faac35b2bb6219e6e5a642b92085730f5"); // Undead
            case 85 -> new MonsterActionTable(2438, "5fd689c843c81f860d7129b304e100eec1b22ea28fb4089171a30093d372e650"); // Skeleton
            case 86 -> new MonsterActionTable(2067, "9751d835da569bfda2074074847c240f6c33a91c4fcefd3c66e9859a61245426"); // Will-o'-Wisp
            case 92 -> new MonsterActionTable(2314, "3db7bf461efcd6e16d76144c76fe8637dc041c6d0595f780f7f57c88e51eb634"); // Salamander
            case 95 -> new MonsterActionTable(2340, "14e3d14e5c6919beca30d5a51a4f30314ce942727dbbfc1fc8fbedaebce83ba8"); // Dark Elf
            case 96 -> new MonsterActionTable(2619, "500150950ef0022e19cb6f5b77e89479d27f66b54fc071eefda88d02189cef0c"); // Baby Dragon
            case 98 -> new MonsterActionTable(2523, "a27f1635993d841f502302d6eb39e03e999b256a8606592d20fb8b149de5cec9"); // Cute Cat
            case 99 -> new MonsterActionTable(2131, "c1dfe2a2d913b0e0984421b87f687376e8ff0aa2c3ba56a07fd82c8b9968202d"); // Arrow Shooter
            case 104 -> new MonsterActionTable(1969, "56360e5aa031db0c5b4dd3970b15851952868fc19ad5a5621b2acb6fee22e642"); // Slime
            case 105 -> new MonsterActionTable(2340, "8470b2a55e01b4b02e39ef6cbcd8684162e7b5c63668586b4eab931c72801e8c"); // Fowl Fighter
            case 106 -> new MonsterActionTable(2142, "7c7979dac83b783fb7c03e97b394654f77d2b2045dc4a12fe56cc18b16c26c4e"); // Killer Bird
            case 113 -> new MonsterActionTable(2142, "5f731fd7c3b41d935fc2f2ae03c39b27bf0a71bb6002cdae9975a0f370fc50de"); // Deadly Spider
            case 115 -> new MonsterActionTable(2067, "6e615d050e70b5978b45fe6d4ed7b994f474f6a85807e26cc83646ba91de4b0b"); // Tricky Bat
            case 116 -> new MonsterActionTable(2438, "de4655060e3b462645fb73e23dedd7cc5b4d89eeadd9d2b25039f9f5cf63eb11"); // Mr.Bone
            case 118 -> new MonsterActionTable(2276, "7d036374da7dbbb983d54c89f720fb67b6bf561c1ba14d8e36895a9265525ef3"); // Death Purger
            case 127 -> new MonsterActionTable(1969, "3a7bfa6a51df1acbe948471fa62661369ad0068e6596b26afe6e6bc559acde7f"); // Roulette Face
            case 128 -> new MonsterActionTable(2619, "535944f49f1f9e6ea9bc17c2b80b0cc1c14f885d69f7670b045f429acfeb397f"); // Swift Dragon
            default -> null;
        };
    }
}
