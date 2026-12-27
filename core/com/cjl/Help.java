package com.cjl;

public class Help {
    public static final String TEXT =
        "== CJL HELP ==\n" +
        "\n" +
        "BASICS\n" +
        " kip@ name          use a library (optional, at the top)\n" +
        " Func_():           required\n" +
        " Send.get#<< \"hello: \":\"+ name +\" <<#\n" +
        " Send.get#<< $(name)$ <<#\n" +
        " name = Freeakpe-(\"enter name: \") .f\n" +
        "\n" +
        "FUNCTIONS AND CONDITIONS (close with z:f)\n" +
        " Require! greet(x): ... z:f    then: greet(\"Sam\")\n" +
        " (if x == 1: ... z:f\n" +
        " (elif x < 1: ... z:f\n" +
        " (else: @ ... F. ... z:f       F. stops the program\n" +
        " only one (if per program\n" +
        "\n" +
        "LISTS AND RANDOM\n" +
        " Ray.tally[a&b&c]:\n" +
        " index'0':x          counting starts at 0\n" +
        " random.pocki(0, 45)   random number\n" +
        " random.gier(\"word\")   random letter\n" +
        " random.line()         random item from the list\n" +
        "\n" +
        "FILES\n" +
        " os.soviern(\"data.txt\"@\"x\") as file:\n" +
        " file:(\"text\"@\"w\")\n" +
        " file.close\n" +
        " t = os.soviern(\"data.txt\"@\"r\")\n" +
        "\n" +
        "PHONE AND WEB\n" +
        " light<jr = 50>                    brightness 0-100\n" +
        " <net# = browser(https://site.com)>\n" +
        " snif_tamplates.(page.html)\n" +
        "\n" +
        "LIBRARY neutrol_net\n" +
        " neuron(12@22@63*)\n" +
        " <control@ << \"http://localhost:3940\" >> >\n" +
        " Network:@robloxstudio.com(read):   then: mcp&   (PC only)\n" +
        "\n" +
        "LIBRARY gemini\n" +
        " Prompt.gemini = \"\"\"rules for the AI\"\"\"\n" +
        " humman*emosi = #<< \"\"\"personality\"\"\">>\n" +
        " $<model = gemini-3.8-flash>$\n" +
        " os.ferinkey = (api_key_gemini)\n" +
        " Freeakpe-(\"you: \").lowerfish:gemini\n" +
        "\n" +
        "TERMINAL\n" +
        " help\n" +
        " cjl run <file>\n" +
        " baypass install <name>\n" +
        " so server <url>\n" +
        " so pull marketplace\n" +
        " so pull <name>\n" +
        " so pos <folder>\n" +
        " export api_key_gemini = 'your key'\n" +
        " sh <android command>\n" +
        "\n" +
        "TIPS\n" +
        " 1. Test small pieces first, then combine them.\n" +
        " 2. Check that every block ends with z:f.\n" +
        " 3. Upper and lower case are different (Name is not name).\n" +
        " 4. Never put API keys in code or in the market folder.\n" +
        " 5. Read a library before you use it.\n" +
        " 6. Use ports 1024 and above.\n" +
        "";
}
