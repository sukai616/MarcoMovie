"""Exercise the actual filter-continue paging code and its previous button counterexample."""
import os, subprocess, tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HOME = 'android-tv/src/main/java/com/pilipala/marcomovie/HomeScreen.java'
OLD_COMMIT = '99ab402f2a5ef3a90c9b3f7767aa09db32f31a1d'
JAVA = Path(os.environ['MARCOMOVIE_JDK']) / 'bin'
SUFFIX = '.exe' if os.name == 'nt' else ''
old = subprocess.check_output(['git', 'show', OLD_COMMIT + ':' + HOME], cwd=ROOT).decode('utf8')


def method_body(text, signature):
    start = text.index(signature)
    at = text.index('{', start)
    end = at + 1
    depth = 1
    while depth:
        depth += (text[end] == '{') - (text[end] == '}')
        end += 1
    return text[start:end]


old_method = method_body(old, '    void updateFilterContinueButton() {')
source = (ROOT / HOME).read_text(encoding='utf8')
fixed_method = method_body(source, '    void updateFilterContinueButton() {')

with tempfile.TemporaryDirectory(prefix='filter-auto-paging-') as directory:
    work = Path(directory)
    for label, method in [('old', old_method), ('fixed', fixed_method)]:
        harness = '''import java.util.*;
public class FilterCheck {
  static class View {static int VISIBLE=0,GONE=8;}
  static class More {String text=""; int visibility=View.GONE;
    void setText(String s){text=s;} void setVisibility(int v){visibility=v;}}
  static class State {boolean ready=true,categoryFailed=false; int page=1,pages=5;
    List<Object> videos=new ArrayList<>(); Map<String,String> selectedFilters=new LinkedHashMap<>();}
  State state=new State(); More more=new More(); int COLUMNS=6; int autoLoads;
  private int filterAutoPage=-1,filterAutoVideos=-1,filterAutoTries;
  void maybeAutoLoadMore(){autoLoads++;}
  METHOD
  static void check(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("PASS "+s);}
  public static void main(String[] args){
    FilterCheck h=new FilterCheck();
    h.state.selectedFilters.put("area","US");
    h.state.videos.add(new Object());h.state.videos.add(new Object());
    h.updateFilterContinueButton();
    check(h.autoLoads==1,"filtered short list auto-loads next page");
    check(h.more.visibility==View.GONE,"no continue button is shown");
    h.updateFilterContinueButton();
    check(h.autoLoads==1,"same page triggers only once");
    h.state.page=2;h.updateFilterContinueButton();
    check(h.autoLoads==2,"next page triggers again");
    h.state.page=3;h.updateFilterContinueButton();
    h.state.page=4;h.updateFilterContinueButton();
    check(h.autoLoads==3,"stops after three tries without new matches");
    for(int i=0;i<12;i++)h.state.videos.add(new Object());
    h.state.page=5;h.updateFilterContinueButton();
    check(h.autoLoads==3,"enough results no longer auto-load");
  }}'''.replace('METHOD', method)
        p = work / 'FilterCheck.java'
        p.write_text(harness, encoding='utf8')
        subprocess.run([str(JAVA / ('javac' + SUFFIX)), '-encoding', 'UTF-8', '-d', str(work), str(p)], check=True)
        r = subprocess.run([str(JAVA / ('java' + SUFFIX)), '-cp', str(work), 'FilterCheck'], capture_output=True, text=True)
        print(label, r.returncode, r.stdout, r.stderr)
        assert (r.returncode != 0 if label == 'old' else r.returncode == 0)
