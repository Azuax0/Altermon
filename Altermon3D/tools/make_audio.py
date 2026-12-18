"""Original deterministic PCM sound design; Python standard library only."""
from pathlib import Path
import math
import random
import struct
import wave

ROOT = Path(__file__).resolve().parents[1]
RATE = 22050
random.seed(1812)

def save(name, duration, generator):
    path = ROOT / 'assets' / 'audio' / (name + '.wav')
    values = [max(-1., min(1., generator(i / RATE))) for i in range(int(duration * RATE))]
    with wave.open(str(path), 'wb') as out:
        out.setparams((1, 2, RATE, len(values), 'NONE', 'not compressed'))
        out.writeframes(b''.join(struct.pack('<h', int(v * 24000)) for v in values))
    print(path.name, len(values), 'samples')

def tone(t, hz):
    return math.sin(2 * math.pi * t * hz)

save('step', .09, lambda t: random.uniform(-.2,.2) * math.exp(-t * 55) + .2 * tone(t, 155) * math.exp(-t * 70))
save('pulse', .26, lambda t: .45 * tone(t, 440 - 300*t) * math.exp(-t*17) + random.uniform(-.13,.13) * math.exp(-t*35))
save('anchor', .38, lambda t: (.27*tone(t, 220) + .18*tone(t,330))*math.exp(-t*9))
save('break', .4, lambda t: (.25*tone(t, 660) + .18*tone(t,990) + .1*tone(t,1320))*math.exp(-t*8))
save('hit', .18, lambda t: (.3*tone(t, 100) + random.uniform(-.15,.15))*math.exp(-t*25))
save('hello', .55, lambda t: .22*tone(t, 523 if t < .2 else 659)*math.sin(math.pi*t/.55)**2)
save('win', 1.2, lambda t: .25*tone(t, [392,494,587,784][min(3,int(t*4))])*math.exp(-(t%0.25)*9)*min(1, (1.2-t)*4))

def ambience(t):
    # An understated pentatonic wind-chime, exact loop seam at twelve seconds.
    phrase = 0.
    for start, note in [(0,196), (2.3,294), (5,330), (7.2,392), (9.1,294)]:
        dt = t-start
        if dt >= 0:
            phrase += .055*(tone(dt,note)+.3*tone(dt,2*note))*math.exp(-dt*1.8)*min(1,dt*30)
    return phrase * min(1,t*2,(12-t)*2)

save('garden', 12., ambience)
