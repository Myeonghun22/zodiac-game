#if UNITY_EDITOR
using UnityEngine;
using UnityEditor;
using TMPro;
using UnityEditor.SceneManagement;

public class FontReplacer : EditorWindow
{
    private TMP_FontAsset newFont;

    [MenuItem("Tools/한글 폰트 일괄 적용")]
    static void Open() => GetWindow<FontReplacer>("Font Replacer");

    void OnGUI()
    {
        newFont = (TMP_FontAsset)EditorGUILayout.ObjectField(
            "NotoSansKR Font", newFont, typeof(TMP_FontAsset), false);

        if (newFont != null && GUILayout.Button("현재 씬 전체 적용"))
        {
            var texts = FindObjectsOfType<TMP_Text>(true);
            int count = 0;
            foreach (var t in texts)
            {
                Undo.RecordObject(t, "Replace Font");
                t.font = newFont;
                EditorUtility.SetDirty(t);
                count++;
            }
            EditorSceneManager.MarkSceneDirty(
                EditorSceneManager.GetActiveScene());
            Debug.Log($"[FontReplacer] {count}개 텍스트에 폰트 적용 완료");
        }
    }
}
#endif