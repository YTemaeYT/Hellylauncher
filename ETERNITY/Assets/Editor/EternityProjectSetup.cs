#if UNITY_EDITOR
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;
using System.IO;

public static class EternityProjectSetup
{
    [MenuItem("ETERNITY/Generate Prototype Scene")]
    public static void Generate()
    {
        if (!Directory.Exists("Assets/Scenes")) Directory.CreateDirectory("Assets/Scenes");
        Scene scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);

        RenderSettings.ambientLight = new Color(0.48f, 0.50f, 0.62f);
        RenderSettings.fog = true;
        RenderSettings.fogColor = new Color(0.58f, 0.67f, 0.82f);
        RenderSettings.fogDensity = 0.003f;

        GameObject ground = GameObject.CreatePrimitive(PrimitiveType.Plane);
        ground.name = "Eldoria_Ground";
        ground.transform.localScale = new Vector3(12, 1, 12);
        ground.GetComponent<Renderer>().sharedMaterial = MakeMaterial(new Color(0.20f, 0.34f, 0.29f));

        for (int i = 0; i < 24; i++)
        {
            float angle = i * Mathf.PI * 2f / 24f;
            Vector3 p = new Vector3(Mathf.Cos(angle) * Random.Range(12f, 48f), 0,
                                    Mathf.Sin(angle) * Random.Range(12f, 48f));
            GameObject tree = GameObject.CreatePrimitive(PrimitiveType.Cylinder);
            tree.name = "Eldoria_Tree_Trunk";
            tree.transform.position = p + Vector3.up;
            tree.transform.localScale = new Vector3(0.45f, 1.5f, 0.45f);
            tree.GetComponent<Renderer>().sharedMaterial = MakeMaterial(new Color(0.28f, 0.16f, 0.10f));
            GameObject crown = GameObject.CreatePrimitive(PrimitiveType.Sphere);
            crown.name = "Eldoria_Tree_Crown";
            crown.transform.position = p + Vector3.up * 3.2f;
            crown.transform.localScale = Vector3.one * 2.6f;
            crown.GetComponent<Renderer>().sharedMaterial = MakeMaterial(new Color(0.12f, 0.38f, 0.25f));
        }

        GameObject player = GameObject.CreatePrimitive(PrimitiveType.Capsule);
        player.name = "ETERNITY_Player";
        player.transform.position = new Vector3(0, 1.2f, 0);
        player.GetComponent<Renderer>().sharedMaterial = MakeMaterial(new Color(0.48f, 0.42f, 0.85f));
        Object.DestroyImmediate(player.GetComponent<CapsuleCollider>());
        CharacterController cc = player.AddComponent<CharacterController>();
        cc.height = 2f; cc.radius = 0.42f; cc.center = new Vector3(0, 1, 0);
        EternityPlayerController controller = player.AddComponent<EternityPlayerController>();

        GameObject pivot = new GameObject("CameraPivot");
        pivot.transform.position = player.transform.position + Vector3.up * 1.5f;
        pivot.transform.SetParent(player.transform);
        controller.cameraPivot = pivot.transform;

        GameObject cam = new GameObject("Main Camera");
        cam.tag = "MainCamera";
        Camera camera = cam.AddComponent<Camera>();
        camera.fieldOfView = 65;
        cam.AddComponent<AudioListener>();
        cam.transform.position = pivot.transform.position + new Vector3(0, 3.2f, -6.5f);
        cam.transform.LookAt(pivot.transform.position + Vector3.up * 0.4f);
        CameraFollow follow = cam.AddComponent<CameraFollow>();
        follow.target = pivot.transform;

        GameObject enemy = GameObject.CreatePrimitive(PrimitiveType.Cube);
        enemy.name = "Training_Dummy";
        enemy.transform.position = new Vector3(0, 0.8f, 5);
        enemy.transform.localScale = new Vector3(1.1f, 1.6f, 0.7f);
        enemy.GetComponent<Renderer>().sharedMaterial = MakeMaterial(new Color(0.72f, 0.22f, 0.28f));
        enemy.AddComponent<EternityEnemy>();

        GameObject light = new GameObject("Sun");
        Light sun = light.AddComponent<Light>();
        sun.type = LightType.Directional; sun.intensity = 1.25f;
        light.transform.rotation = Quaternion.Euler(48, -32, 0);

        new GameObject("ETERNITY_HUD").AddComponent<EternityHUD>();

        EditorSceneManager.SaveScene(scene, "Assets/Scenes/ETERNITY_Prototype.unity");
        EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene("Assets/Scenes/ETERNITY_Prototype.unity", true) };
        Debug.Log("ETERNITY prototype scene generated.");
    }

    static Material MakeMaterial(Color color)
    {
        Shader shader = Shader.Find("Universal Render Pipeline/Lit");
        if (shader == null) shader = Shader.Find("Standard");
        Material mat = new Material(shader);
        mat.color = color;
        return mat;
    }
}
#endif
