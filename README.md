# CJL

## Build the APK on GitHub
Upload CJL.zip to your repository, add .github/workflows/unzip.yml, then run it from the Actions tab.

## Run on a PC (needs JDK 17)
    ./cjl.sh run contoh/halo.cjl      (Windows: cjl.bat run contoh\halo.cjl)

## Terminal commands
    cjl run <file>
    baypass install <name>
    so server <url>  |  so pull marketplace  |  so pull <name>  |  so pos <folder>
    export api_key_gemini = '...'

## Syntax
    kip@ name                  (optional, at the top)
    Func_():                   (required)
    Send.get#<< "text: ":"+ x +" <<#      Send.get#<< $(x)$ <<#
    x = Freeakpe-("prompt: ") .f
    Require! name(a, b): ... z:f
    (if x == 1: ... z:f   (elif ... z:f   (else: @ ... F. ... z:f
    os.soviern("file"@"r" | "x")   as file: / file:("text"@"w") / file.close
    Ray.tally[a&b&c]:   index'0':x
    random.pocki(0, 45)   random.gier("word")   random.line()
    light<jr = 15>   <net# = browser(https://...)>   snif_tamplates.(page.html)
    kip@ neutrol_net: neuron(1@2@63*), <control@ << "http://localhost:3940" >> >, Network:@game.com(read): mcp&
    kip@ gemini: Prompt.gemini, humman*emosi, $<model = ...>$, os.ferinkey, Freeakpe-("you: ").lowerfish:gemini
