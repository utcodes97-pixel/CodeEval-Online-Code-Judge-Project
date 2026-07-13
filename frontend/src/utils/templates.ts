// Default starter code per language so the editor is never empty.
export const STARTER_CODE: Record<string, string> = {
  cpp: `#include <bits/stdc++.h>
using namespace std;

int main() {
    ios::sync_with_stdio(false);
    cin.tie(nullptr);
    // Read input and write output here.
    return 0;
}
`,
  java: `import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        // Read input and write output here.
    }
}
`,
  python: `import sys
input = sys.stdin.readline

def main():
    # Read input and write output here.
    pass

if __name__ == "__main__":
    main()
`,
};

// Persist per-problem drafts in localStorage (auto-save).
export function draftKey(problemId: number, langCode: string): string {
  return `oj_draft_${problemId}_${langCode}`;
}
