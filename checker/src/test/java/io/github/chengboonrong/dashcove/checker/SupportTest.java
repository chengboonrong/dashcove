package io.github.chengboonrong.dashcove.checker;
import org.junit.Test;
import static io.github.chengboonrong.dashcove.checker.Support.*;
import static org.junit.Assert.assertEquals;
public class SupportTest {
    private final String[] none={}, arm={"arm64-v8a"}, old={"armeabi-v7a"}, x64={"x86_64"};
    @Test public void arm64Only(){assertEquals(Verdict.READY,evaluate(28,arm,arm,none));}
    @Test public void mixed(){assertEquals(Verdict.READY,evaluate(29,new String[]{old[0],arm[0]},arm,old));}
    @Test public void arm32(){assertEquals(Verdict.ARCH,evaluate(29,old,none,old));}
    @Test public void intel64(){assertEquals(Verdict.ARCH,evaluate(34,x64,x64,none));}
    @Test public void oreo(){assertEquals(Verdict.VERSION,evaluate(27,arm,arm,none));}
    @Test public void oreo32(){assertEquals(Verdict.BOTH,evaluate(26,old,none,old));}
    @Test public void oldAndroid(){assertEquals(Verdict.LEGACY,evaluate(25,arm,arm,none));}
    @Test public void empty(){assertEquals(Verdict.UNKNOWN,evaluate(29,none,none,none));}
    @Test public void conflicting(){assertEquals(Verdict.UNKNOWN,evaluate(29,arm,none,old));}
}
