package reveliox.gameExample;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.ModelLoader;
import com.badlogic.gdx.audio.AudioDevice;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.environment.PointLight;
import com.badlogic.gdx.graphics.g3d.loader.G3dModelLoader;
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader;
import com.badlogic.gdx.graphics.g3d.model.Animation;
import com.badlogic.gdx.graphics.g3d.shaders.DefaultShader;
import com.badlogic.gdx.graphics.g3d.utils.*;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.UBJsonReader;
import net.mgsx.gltf.loaders.gltf.GLTFAssetLoader;
import net.mgsx.gltf.loaders.gltf.GLTFLoader;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main implements ApplicationListener {
    private SpriteBatch batch;
    private Texture image;
    private ModelBatch modelBatch;
    private PerspectiveCamera camera;
    private ModelInstance instance;
    private ModelInstance sphere;

    private Environment environment;
    private int x;
    private float y;

    private ModelInstance objeto;
    private CameraInputController camController;

    public AssetManager assets;
    public Array<ModelInstance> instances = new Array<ModelInstance>();

    private boolean loading;

    private AnimationController animController;
    private boolean inicioPalanca;

    private Shader shader;

    private Renderable renderable;
    private RenderContext renderContext;

    private ShaderProvider shaderProvider;

    private FrameBuffer fbo;

    private SpriteBatch spriteBatch;
    private ShaderProgram bloomShader;

    @Override
    public void create() {
        String vert = Gdx.files.internal("./test.vertex.glsl").readString();
        String frag = Gdx.files.internal("./test.fragment.glsl").readString();
        shaderProvider = new DefaultShaderProvider(new DefaultShader.Config(vert, frag));

        y = 2f;
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");

        modelBatch = new ModelBatch();
        ModelBuilder builder = new ModelBuilder();

        var model = builder.createBox(2f, 2f, 2f, new Material(ColorAttribute.createDiffuse(Color.CORAL)),
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);

        inicioPalanca = false;

        instance = new ModelInstance(model);

        var modelSphere = builder.createSphere(2f, 2f, 1f, 20,20, new Material(ColorAttribute.createDiffuse(Color.GREEN)),
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);

        sphere = new ModelInstance(modelSphere);

        sphere.transform.setTranslation(-2f, 0f,0f);

        camera = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(5f, 5f, 5f);
        camera.lookAt(0, 0, 0);
        camera.near = 0.1f;
        camera.far = 100f;
        camera.update();

        camController = new CameraInputController(camera);
        Gdx.input.setInputProcessor(camController);

        ModelBuilder modelBuilder = new ModelBuilder();
        model = modelBuilder.createSphere(2f, 2f, 2f, 20, 20,
            new Material(),
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal | VertexAttributes.Usage.TextureCoordinates);

        Material redMaterial = new Material(
            ColorAttribute.createDiffuse(0.1f, 0.8f, 0.1f, 1f),      // Verde difuso
            ColorAttribute.createSpecular(0.1f, 0.9f, 0f, 1f),     // Verde especular (el brillo)
            FloatAttribute.createShininess(100f),
            ColorAttribute.createEmissive(0.1f, 0.9f, 0f, 1f)
        );

        PointLight orangeLight = new PointLight();
        orangeLight.set(
            0f, 0.8f, 0.1f,
            0f, 0f, 0f,
            10f
        );



        redMaterial.set(FloatAttribute.createAlphaTest(0.25f));

        Model greenModel = builder.createBox(2f, 2f, 2f, redMaterial,
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);

        ModelInstance instance = new ModelInstance(greenModel);
        instances.add(instance);

        Material whiteMaterial = new Material(
            ColorAttribute.createDiffuse(1f, 1f, 1f, 1f),
            ColorAttribute.createSpecular(1f, 1f, 1f, 1f),
            FloatAttribute.createShininess(64f)
        );

        Model whiteSphereModel = builder.createSphere(1f, 1f, 1f, 20, 20, whiteMaterial,
            VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);

        for (int x = -5; x <= 5; x += 2) {
            for (int z = -5; z <= 5; z += 2) {
                ModelInstance sphereInstance = new ModelInstance(whiteSphereModel, x, 0, z);
                instances.add(sphereInstance);
            }
        }

        // Luz
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.05f, 0.05f, 0.05f, 1f));
        environment.add(new DirectionalLight().set(0.3f, 0.3f, 0.3f, -1f, -1f, -0.5f));
        environment.add(orangeLight);
        assets = new AssetManager();
        assets.setLoader(SceneAsset.class, ".gltf", new GLTFAssetLoader());
       // assets.load("data/convertedModel.gltf", SceneAsset.class);
        loading = false;
        renderContext = new RenderContext(new DefaultTextureBinder(DefaultTextureBinder.LRU, 1));

        //shader = new TestShader();
        //shader.init();
        //shader.begin(camera, renderContext);
        // luego, en render o en un método de callback:



        spriteBatch = new SpriteBatch();

        fbo = new FrameBuffer(
            Pixmap.Format.RGBA8888,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        bloomShader = new ShaderProgram(
            Gdx.files.internal("bloom.vert"),
            Gdx.files.internal("bloom.frag")
        );

        if(!bloomShader.isCompiled())
            System.out.println(bloomShader.getLog());

        Vector3 cubePos = new Vector3();
        instances.first().transform.getTranslation(cubePos);

        Vector3 screen = new Vector3(cubePos);
        camera.project(screen);

        bloomShader.bind();
        bloomShader.setUniformf("u_lightPos", screen.x, screen.y);
        bloomShader.setUniformf("u_resolution",
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight());


    }



    @Override
    public void resize(int width, int height) {
        System.out.println("Resized to:" + width);
    }

    private boolean primeraCargacion = true;
    @Override
    public void render() {
        if (assets.update() && primeraCargacion == false) { // true si ya terminó
            SceneAsset modeloPalanca = assets.get("data/convertedModel.gltf", SceneAsset.class);
            ModelInstance palanca = new ModelInstance(modeloPalanca.scene.model);
            animController = new AnimationController(palanca);


            if (!modeloPalanca.animations.isEmpty()) {
                // tomamos la primera animación, o buscar por nombre exacto
                Animation animation = modeloPalanca.animations.get(0);
                animation.duration = 1000f;
                animController.setAnimation(animation.id, -1); // -1 = loop infinito
            }
            instances.add(palanca);
            loading = true;
            primeraCargacion = true;
        }

        camController.update();
        fbo.begin();
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        modelBatch.begin(camera);
        for(ModelInstance instance : instances)
            modelBatch.render(instance, environment);

        float delta = Gdx.graphics.getDeltaTime();
        if(animController != null) animController.update(delta);

        modelBatch.end();
        fbo.end();


// PASO 2: aplicar bloom y dibujar en pantalla
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        spriteBatch.setShader(bloomShader);
        spriteBatch.begin();
        spriteBatch.draw(
            fbo.getColorBufferTexture(),
            0, 0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            0, 0, 1, 1
        );
        spriteBatch.end();
        spriteBatch.setShader(null);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
