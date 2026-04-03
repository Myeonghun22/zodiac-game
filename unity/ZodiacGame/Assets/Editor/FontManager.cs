// FontManager.cs - 싱글톤으로 관리
public class FontManager : MonoBehaviour
{
    public static FontManager Instance;
    public TMP_FontAsset koreanFont;

    void Awake()
    {
        if (Instance == null)
        {
            Instance = this;
            DontDestroyOnLoad(gameObject);
        }
        else Destroy(gameObject);
    }
}